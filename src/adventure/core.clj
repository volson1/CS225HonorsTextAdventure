(ns adventure.core
  (:require [clojure.string :as str]
            [clojure.core.match :refer [match]]))

;; # Adventure
;;
;; A starting point for the adventure project.  This runs as-is: you can walk
;; between the two rooms and quit.  Everything else is up to you.
;; See adventure.md for the requirements.

;; # The world

(def init-locations
  {:starting {:desc "You are standing in a busy market. Everyone around you is chatting cheerfully. Suddenly, screaming starts.
                     You turn around and see the person in front of you slowly turning to stone. You look around wildly and see that
                     everyone around you is turning to stone. You look down at yourself and see you are unchanged. A bright flash 
                     blinds you for a few seconds. Once you recover you see an old man in front of you. He says, 'As you can see,
                     we are under a dark spell. And you are the only one who can save us all.' You notice the tips of the old
                     man's fingers turning to stone. A bow and arrow suddenly appears in your hands along with a map. The old man says, 
                     'A dark sorcerer has cursed this land and you will need to brew a potion to break this spell and forge a weapon to 
                     kill the sorcerer so he never harms us again.' The mouth of old man, was then covered in stone. He gives you one 
                     last look before closing his eyes. The stone slowly covers him completely. You look down at the objects in
                     your hand. You suppose you are now on a quest. You see the first location on the map is an ocean. Do you want to
                     go there?"
              :title "in a busy market"
              :contents #{}}
   
   :ocean {:desc ""
           :title "on the shore of an ocean"
           :contents #{:charybdis :shard1 :potion1}}
   :forest {:desc ""
            :title "in the forest"
            :contents #{:giant_owl :shard2 :potion2}}
   :field {:desc ""
           :title "in the field"
           :contents #{:griffin :shard3 :potion3}}
  :mountain {:desc ""
             :title "in the mountain"
             :contents #{:chimera :shard4 :potion4}}
  :castle1 {:desc "You walk through the door of the castle and enter a large, elaborate foyer. Crystal chandeliers fill the ceiling
                   and the black wallpaper is accented with gold and jewels. The marble floor beneath you echoes with your
                   footsteps. You walk up the spiraling staircase in the center of the room."
           :title "in the entrance of the castle"
           :contents #{:boobytrap1}}
   :castle2 {:desc "You ascend step after step, the staircase slowly narrowing until you can barely make your way up. Finally 
                    you reach a landing."
             :title "in the middle of the castle"
             :contents #{:boobytrap2}}
   :castle3 {:desc "The wall opens up in front of you to display a dark, misty corridor. As you walk across, you hear strange noises, pops
                    and sudden bangs. Once you reach the end, you enter a lavish room with spellbooks strewn across mahogany tables and
                    a tall man standing in front of a roaring green-blue fire. He turns to face you and tilts his head. 'Ah, there you are.'"
             :title "in the heart of the castle"
             :contents #{:darksorcerer}}})

(def init-items
  {:shard1 {:desc "An intricately designed hilt, with loops of metal that is suprisingly comfortable to hold."
             :name "hilt of sword"}
   :shard2 {:desc "An iron crossguard in the shape of raven's wings."
            :name "crossguard of sword"}
   :shard3 {:desc "A long shard of metal with a double edge. Abruptly cut off, with no point. On the blade you can read
                   'With this sword'"
            :name "middle of the blade"}
   :shard4 {:desc "The second half of the blade tipped with a wickedly sharp point. You can now read the full inscription 
                   'With this sword victory is imminent'."
            :name "final piece of blade"}
   
   :potion1 {:desc "A light green algae with a long thin, stem and leaves that grow outwards in a pinwheel fashion. 
                    They are angled to form a wineglass shape."
            :name "mermaid's wine glass"}
   :potion2 {:desc "A mushroom with a white stem and a long, brown cap that looks honeycombed."
             :name "morels mushroom"}
   :potion3 {:desc "A deep purple, orchid like flower. It's petals are arranged such that it looks like a bat and it has thin strands growing 
                    from its center that look like whiskers."
             :name "black bat flower"}
   :potion4 {:desc "Gem like berries in various shades of blue and purple. Just looking at them is mesmerizing."
             :name "porcelin berries"}
   
   :boobytrap1 {:desc "You notice a pattern on the stones in front of you. Do you want to keep moving forward or throw a nearby stone?"
                :name "poison gas"}
   :boobytrap2 {:desc "You are at a dead end. On the wall in front of you is the inscription, 'In case you forget,
                       tap 3 to the top and 4 to left'. Next to the words is a grid of 20 stones with a mark in the center. What
                       stone do you want to tap (Type 2 numbers, the first being the column and the second being the row)"
                :name "walls close in"}
   })

(def init-adventurer
  {:location :foyer
   :inventory #{}
   :tick 0
   :seen #{}})

(def init-state
  {:rooms init-locations
   :items init-items
   :adventurer init-adventurer})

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

(defn quit [state]
  (println "Goodbye!")
  (assoc state :done true))

;; # Dispatch

(defn respond
  "Given a state and a canonicalized command, carry it out and return the new state."
  [state command]
  (match command
    ;; TODO: n/s/e/w, east, west, look, examine, inventory, take, drop, ...
    [:quit]        (quit state)
    :else          (do (println "I don't understand.") state)))

;; # Main loop

(defn -main
  "Initialize the adventure.  Run with `clojure -M:run`."
  [& args]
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
