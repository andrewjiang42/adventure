(ns adventure.core
  (:require [clojure.string :as str]
            [clojure.core.match :refer [match]]))

;; # Adventure
;;
;; A starting point for the adventure project.  This runs as-is: you can walk
;; between the two rooms and quit.  Everything else is up to you.
;; See adventure.md for the requirements.

;; # The world

(def init-rooms
  {:gate {:desc "Once you enter you can only leave through the dragon's den. Proceed at your own risk."
           :title "at the entrance of the dragon's cave"
           :dir {:east :cave-entrance}
           :contents #{}
           :enemies #{}}
   :cave-entrance {:desc "The gate behind you closes and locks."
              :title "in the dragon's cave"
              :dir {:south :dungeon1 :east :fungus-forest}
              :contents #{}
              :enemies #{}}
   :dungeon1 {:desc "It is very dark. You hear creatures crawling about, you hear a clinking sound, and you smell a rotten smell."
             :title "in the dungeon"
             :dir {:north :cave-entrance :south :dungeon-troll :east :dungeon-strongbox}
             :contents #{}
             :enemies #{}}
   :dungeon-troll {:desc "Uh oh! There's a troll!"
             :title "in the dungeon"
             :dir {:north :dungeon1}
             :contents #{:strongboxkey}
             :enemies #{:troll}}
   :dungeon-strongbox {:desc "You feel there is something shiny in here."
            :title "in the dungeon"
            :dir {:west :dungeon1 :east :dungeon2}
            :contents #{:strongbox}
            :enemies #{}}
   :dungeon2 {:desc "It is very dark. You feel lost."
              :title "in the dungeon"
              :dir {:west :dungeon-strongbox :east :dungeon3}
              :contents #{}
              :enemies #{}}
   :dungeon3 {:desc "It is very dark."
              :title "in the deep dungeon"
              :dir {:west :dungeon2 :north :dungeon4}
              :contents #{}
              :enemies #{}}
   :dungeon4 {:desc "It is very dark. You heard a hissing sound nearby."
              :title "in the dungeon"
              :dir {:west :mineshaft :south :dungeon3 :north :coffer-room}
              :contents #{}
              :enemies #{}}
   :mineshaft {:desc "You hear hissing noises. There's a spider!"
              :title "in the ruins of a collapsed mineshaft"
              :dir {:west :fungus-forest :east :dungeon4 :north :geode-cavern}
              :contents #{:vault :vaultkey}
              :enemies #{:spider}}
   :fungus-forest {:desc "You traverse through the terrain. There doesn't seem to be much to do here."
               :title "in the fungus forest"
               :dir {:west :cave-entrance :east :mineshaft}
               :contents #{}
               :enemies #{}}
   :geode-cavern {:desc "Your torchlight reflects off the surrounding amethyst. The room glitters around you. Yet you hear a high-pitched cackle. A goblin awaits!"
               :title "in the geode cavern"
               :dir {:south :mineshaft :east :coffer-room}
               :contents #{:cofferkey}
               :enemies #{:goblin}}
   :coffer-room {:desc "A large coffer sits plainly in the room. You hear a roaring sound in the distance."
               :title "in the coffer room"
               :dir {:west :geode-cavern :south :dungeon4 :east :dragon-den}
               :contents #{:coffer}
               :enemies #{}}
   :dragon-den {:desc "The path behind you fills with magma. This is it. All or nothing."
               :title "in the dragon den"
               :dir {}
               :contents #{}
               :enemies #{:dragon}}
   })

(def init-items
  {:torch {:desc "This is a torch. You use it to explore the darkness around you."
             :name "a torch"}
   :sword {:desc "This is a sword. You use it to fight and defeat enemies."
             :name "a sword"
             :attack 10}
   :shield {:desc "This is a shield. You use it to defend yourself against enemy attacks."
             :name "a shield"
             :defense 10}
   :cofferkey {:desc "This is a coffer key. Use it to unlock the coffer."
               :name "the cofferkey"}
   :strongboxkey {:desc "This is a strongbox key. Use it to unlock the strongbox."
               :name "the strongboxkey"}
   :vaultkey {:desc "This is a vault key. Use it to unlock the vault."
               :name "the vaultkey"}
   :strongbox {:desc "This is a strongbox. Unlock it with a strongboxkey."
                 :name "a strongbox"
                 :unlocked false
               :upgrade 20}
   :coffer {:desc "This is a coffer. Unlock it with a coffer key."
                  :name "a coffer"
                  :unlocked false
            :upgrade 30}
   :vault {:desc "This is a vault. Unlock it with a vault key."
                 :name "a vault"
                 :unlocked false
           :upgrade 40}})

(def init-adventurer
  {:location :gate
   :inventory #{:torch :sword :shield}
   :health 100
   :tick 0
   :seen #{}})

(def init-monsters
  {:troll {:desc ""
           :name "troll"
           :alive true
           :health 40
           :damage 15
           :attack "beat"
           :upgrade 0}
   :goblin {:desc ""
            :name "goblin"
            :alive true
            :health 50
            :damage 45
            :attack "stabbed"
            :upgrade 5}
   :spider {:desc ""
            :name "spider"
            :alive true
            :health 85
            :damage 55
            :attack "bitten and poisoned"
            :upgrade 10}
   :dragon {:desc ""
            :name "dragon"
            :alive true
            :health 250
            :damage 150
            :attack "burned"}})

(def init-state
  {:rooms init-rooms
   :items init-items
   :adventurer init-adventurer
   :monsters init-monsters})

;; # Parsing

(defn canonicalize
  "Turn an input line into a vector of keywords.
  \"Go North!\" => [:go :north]"
  [input]
  (->> (str/split (str/lower-case input) #"[^a-z0-9]+")
       (remove str/blank?)
       (mapv keyword)))

;; # Actions
;;
;; Unlike the interaction MP, these actions print their output directly and
;; return only the new state.

(defn status
  "Say where the adventurer is.  Give the long description on the first visit."
  [state]
  (let [location (get-in state [:adventurer :location])
        room (get-in state [:rooms location])]
    (print (str "You are " (:title room) "."))
    (when-not (contains? (get-in state [:adventurer :seen]) location)
      (print (str " " (:desc room))))
    (println)
    (update-in state [:adventurer :seen] conj location)))

(defn go
  "Move in direction dir, if there is an exit that way."
  [state dir]
  (let [location (get-in state [:adventurer :location])
        dest (get-in state [:rooms location :dir dir])]
    (if (nil? dest)
      (do (println "You can't go that way.")
          state)
      (assoc-in state [:adventurer :location] dest))))

(defn look
  "Give a long description and list the items that are in the room."
  [state]
  (let [location (get-in state [:adventurer :location])
        room (get-in state [:rooms location])
        items (get-in room [:contents])]
    (println (:desc room))
    (if-not (contains? (get-in state [:adventurer :inventory]) :torch) 
      (do 
        (println "You cannot see anything around you. Find a torch.")
        (println)
        state)
      (do
        (print "You raise your torch in front of you. ")
        (if (seq items)
          (do
            (println "You look around and notice some items around you. They are:")
            (doseq [item items]
              (println "-" (get-in state [:items item :name]))))
        (println "You do not notice any items around you."))
      (println)
      state))))

(defn inventory
  "List current items of the adventurer."
  [state]
  (let [items (get-in state [:adventurer :inventory])]
    (print "You scour through your pockets. ")
    (if (seq items)
      (do
        (println "You find some items. They are:")
        (doseq [item items]
             (println "-" (get-in state [:items item :name]))))
      (println "Unfortunately, you do not have anything with you."))
    (println)
    state))

(defn examine
  "Examine an object if it exists in user inventory or is in the room."
  [state object]
  (let [location (get-in state [:adventurer :location])
        room (get-in state [:rooms location])]
    (if (or (contains? (get-in state [:adventurer :inventory]) object) (contains? (get-in room [:contents]) object))
      (let [item (get-in state [:items object])]
        (println (get-in item [:desc])))
      (println "A(n)" (name object) "is not in your inventory or in the room."))
    (println)
    state))

(defn grab
  "Grab an object from the room."
  [state object]
  (let [location (get-in state [:adventurer :location])
        room (get-in state [:rooms location])]
    (if (contains? (get-in room [:contents]) object)
      (if (and (str/ends-with? (name object) "key") (seq (get room :enemies)) (true? (get-in state [:monsters (first (get room :enemies)) :alive])))
        (do
          (println (str "The " (name (first (get room :enemies))) " holds the key. You must kill the " (name (first (get room :enemies))) " to grab the key.\n"))
          state)
        (do
          (println (str "You pick up " (get-in state [:items object :name]) "."))
          (println)
          (-> state
              (update-in [:rooms location :contents] disj object)
              (update-in [:adventurer :inventory] conj object))))
      (do
        (println "A(n)" (name object) "can't be picked up or is not in the room.")
        (println)
        state))))

(defn unload
  "Drop an object in the room."
  [state object]
  (let [location (get-in state [:adventurer :location])]
    (if (contains? (get-in state [:adventurer :inventory]) object)
      (do
        (println (str "You drop " (get-in state [:items object :name]) " in the room."))
        (println)
        (-> state
            (update-in [:rooms location :contents] conj object)
            (update-in [:adventurer :inventory] disj object)))
      (do
        (println "A(n)" (name object) "is not in your inventory.")
        (println)
        state))))

(defn unlock
  "Unlock an unlockable item (strongbox, coffer, or vault)."
  [state object]
  (let [location (get-in state [:adventurer :location])
        contents (get-in state [:rooms location :contents])]
    (if (and (contains? contents object) (or (= object :coffer) (= object :vault) (= object :strongbox)) (contains? (get-in state [:adventurer :inventory]) (keyword (str (name object) "key"))))
      (if (get-in state [:items object :unlocked])
        (do 
          (println "You have already unlocked this item before.\n")
          state)
        (let [upgrade (get-in state [:items object :upgrade])]
          (println (str "You unlock the " (name object) ". You upgrade your health, sword, and shield.\n"))
          (-> state 
              (assoc-in [:items object :unlocked] true)
              (update-in [:adventurer :health] + upgrade)
              (update-in [:items :sword :attack] + upgrade)
              (update-in [:items :shield :defense] + upgrade))))
      (do
        (println (str "A(n) " (name object) " cannot be unlocked, does not exist in the room, or you need to find the key for it.\n"))
        state))))

(defn quit [state]
  (println "Goodbye! Until next time! The dragon remains waiting...")
  (assoc state :done true))

(defn quit2 [state]
  (println "Thanks for playing!")
  (assoc state :done true))

(defn fight
  "Fight the monster in the current room."
  [state object]
  (let [location (get-in state [:adventurer :location])
        enemies (get-in state [:rooms location :enemies])]
    (if (and (contains? enemies object) (true? (get-in state [:monsters object :alive])))
      (let [monster (get-in state [:monsters object])
            player (get-in state [:adventurer])
            player-attack (if (contains? (get-in state [:adventurer :inventory]) :sword)
                            (get-in state [:items :sword :attack])
                            (do
                              (println "You do not have a sword with you to attack. You use your fists.")
                              5))
            player-defense (if (contains? (get-in state [:adventurer :inventory]) :shield)
                             (get-in state [:items :shield :defense])
                             (do
                               (println "You do not have a shield with you. You defend with your bare arms.")
                               5))
            damage-received (max 0 (- (get-in monster [:damage]) player-defense))]
        (cond
          (>= damage-received (get-in player [:health]))
          (do
            (println (str "You were " (get monster :attack) " to death by the " (name object) ".\n"))
            (quit state))
          
          (>= player-attack (get monster :health))
          (let [upgrade (get monster :upgrade)]
            (println (str "You killed the " (name object) "."))
            (if (= object :dragon)
              (do
                (println "\nCongratulations! You successfully slayed the dragon and escaped through the dragon's den!")
                (quit2 state))
              (do
                (println "You upgrade your health, sword, and shield.\n")
                (-> state
                    (assoc-in [:monsters object :alive] false)
                    (assoc-in [:monsters object :health] 0)
                    (update-in [:adventurer :health] - (- damage-received upgrade))
                    (update-in [:items :sword :attack] + upgrade)
                    (update-in [:items :shield :defense] + upgrade)))))
          
          :else
          (do
            (println (str "You and the " (name object) " traded attacks.\n"))
            (-> state
                (update-in [:monsters object :health] - player-attack)
                (update-in [:adventurer :health] - damage-received)))))
      (do
        (println (str "A(n) " (name object) " does not exist in this room or is already dead.\n"))
        state))))

(defn info
  "Show stats of player: health, attack, and damge."
  [state]
  (println "Your player information")
  (println (str "Health: " (get-in state [:adventurer :health])))
  (println (str "Attack: " (if (contains? (get-in state [:adventurer :inventory]) :sword)
                             (get-in state [:items :sword :attack])
                              5)))
  (println (str "Defense: " (if (contains? (get-in state [:adventurer :inventory]) :shield)
                             (get-in state [:items :shield :defense])
                             5)))
  (newline)
  state)


;; # Dispatch

(defn respond
  "Given a state and a canonicalized command, carry it out and return the new state."
  [state command]
  (match command
    ;; North
    [:w]           (go state :north)
    [:north]       (go state :north)
    [:go :north]   (go state :north)
    ;; South
    [:s]           (go state :south)
    [:south]       (go state :south)
    [:go :south]   (go state :south)
    ;; East
    [:d]           (go state :east)
    [:east]        (go state :east)
    [:go :east]    (go state :east)
    ;; West
    [:a]           (go state :west)
    [:west]        (go state :west)
    [:go :west]    (go state :west)

    ;; Look for items and have long description of room
    [:l]            (look state)
    [:look]         (look state)
    [:look :around] (look state)

    ;; Examine item
    [:e object]           (examine state object)
    [:examine object]     (examine state object)

    ;; List inventory
    [:i]           (inventory state)
    [:inventory]   (inventory state)

    ;; Grab an item from the room
    [:g object]     (grab state object)
    [:grab object]  (grab state object)

    ;; Drop an item in the room
    [:u object]     (unload state object)
    [:unload object]  (unload state object)

    [:unlock object] (unlock state object)

    [:fight object] (fight state object)

    [:info] (info state) 

    ;; TODO: unlock (e.g. unlock coffer), fight
    [:quit]        (quit state)
    :else          (do (println "I don't understand.") state)))

;; # Main loop

(defn -main
  "Initialize the adventure.  Run with `clojure -M:run`."
  [& args]
  (println "Welcome to Slay the Dragon! You must slay the dragon to win!")
  (loop [state init-state]
    (let [state (status state)
          _ (println "What do you want to do?")
          _ (print "> ")
          _ (flush)
          line (read-line)]
      (if (nil? line)                   ; end of input (Ctrl+D)
        (quit state)
        (let [new-state (respond state (canonicalize line))]
          (when-not (:done new-state)
            (recur (update-in new-state [:adventurer :tick] inc))))))))
