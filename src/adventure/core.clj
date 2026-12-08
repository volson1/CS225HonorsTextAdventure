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
                     your hand. You suppose you are now on a quest. You see the first location on the map is an ocean. Type 'next' to continue
                     to the ocean."
              :title "in a busy market"
              :expected_inventory #{}
              :contents #{}
              :next :ocean}

   :ocean {:desc "As you come over a hill you finally see the shimmering ocean expanding before you. The days of travel have finally paid
                  off as your boat comes into view. You ready the ship lower the sails and start on your way, heading for the island marked on the map.
                  The sun shines warmly and you tip your head up into it and smell the salty air as you begin to pick up speed. Eventually you approach the 
                  island, and see that there is only one way to shore, you have to sail through a narrow passage between two cliffs. You orient 
                  the ship in the right direction when suddenly a whirlpool begins to form in front of you, growing rapidly. You hear water rushing
                  louder and louder."

           :title "on the shore of an ocean"
           :contents #{:hilt :algae}
           :expected_inventory #{[:hilt] [:algae]}
           :monster :charybdis
           :next :forest}
   :forest {:desc "You enter a large forest. The trees tower over you and the dark green leaves form a shadowy canopy above you. As you walk
                   towards the area marked on the map, you hear the low hum of insects and rustle of small animals. You start to feel 
                   yourself gradually descending. At first you think this is because the ground is at a downward angle. But when you
                   look down you see that you are now ankle deep in dirt that suddenly seems thick and muddy. You try to keep going
                   but after a short while, you can't move any farther. You feel yourself slowly sinking down, down, down..."
            :title "in the forest"
            :contents #{:giant_owl :crossguard :mushroom}
            :expected_inventory #{[:hilt] [:algae] [:crossguard] [:mushroom]}
            :monster :giant_owl
            :next :field}
   :field {:desc "You make your way into a giant plain, grass and wildflowers growing past your knees and stretching as far as the eye
                  can see. You set your sights on the edge of the horizon, knowing you have a long walk ahead of you. At least it's pretty,
                  you stretch out your hand and brush it through the grass as you move. You loose track of time as you walk through the seemingly 
                  endless prairie. When you notice something above grass height up ahead there is a rush of exciment, finally! Something different!
                  But then you notice it's moving towards you..."
           :title "in the field"
           :contents #{:middle :flower}
           :expected_inventory #{[:hilt] [:algae] [:crossguard] [:mushroom] [:middle] [:flower]}
           :monster :griffin
           :next :mountain}
   :mountain {:desc "You reach the base of a snow-topped mountain, with little wildlife and light gray stone. You look up at the 
                    sky-scraping peak and begin to hike upwards. As you walk, the terrain becomes tougher, causing you to
                    have to climb in some places, walk more carefully in others. You then reach a chasm that splits one part of the 
                    mountain from the other. Connecting the two slabs of rock is a long, narrow bridge. It sways slowly with the wind,
                    creaking eerily. Do you want to cross the bridge?"
              :title "in the mountain"
              :contents #{:point :berries}
              :expected_inventory #{[:sword] [:algae] [:mushroom] [:flower] [:berries]}
              :monster :chimera
              :next :castle1}
   :castle1 {:desc "You walk through the door of the castle and enter a large, elaborate foyer. Crystal chandeliers fill the ceiling
                   and the black wallpaper is accented with gold and jewels. The marble floor beneath you echoes with your
                   footsteps. You walk up the spiraling staircase in the center of the room. You ascend step after step, the staircase slowly narrowing until you can barely make your way up. Finally 
                    you reach a landing."
             :title "in the entrance of the castle"
             :expected_inventory #{[:sword] [:algae] [:mushroom] [:flower] [:berries]}
             :trap #{:boobytrap1}
             :next :castle2}
   :castle2 {:desc "The walls around you are lavish, decorated with paintings, sculptures, and jeweled, polished artifacts."
             :title "in the middle of the castle"
             :expected_inventory #{[:sword] [:algae] [:mushroom] [:flower] [:berries]}
             :trap #{:boobytrap2}
             :next :castle3}
   :castle3 {:desc "As you walk across the corridor, you hear strange noises, pops and sudden bangs. When you reach the end, you enter a lavish room with 
                    spellbooks strewn across mahogany tables and a tall man standing in front of a roaring green-blue fire. A large, black cauldron sits beside 
                    the fireplace. He turns to face you and tilts his head. 'Ah, there you are.'"
             :title "in the heart of the castle"
             :monster :dark_sorcerer
             :next nil}})

(def init-items
  {:hilt {:desc "An intricately designed hilt, with loops of metal that is suprisingly comfortable to hold."
          :name "hilt of sword"
          :type_name "hilt"}
   :crossguard {:desc "An iron crossguard in the shape of raven's wings."
                :name "crossguard of sword"
                :type_name "crossguard"}
   :middle {:desc "A long shard of metal with a double edge. Abruptly cut off, with no point. On the blade you can read
                   'With this sword,'"
            :name "middle of the blade"
            :type_name "middle"}
   :point {:desc "The second half of the blade tipped with a wickedly sharp point. You see the words, 'victory is imminent' inscribed
                  into the metal."
           :name "final piece of blade"
           :type_name "point"}

   :algae {:desc "A light green algae with a long thin, stem and leaves that grow outwards in a pinwheel fashion. 
                    They are angled to form a wineglass shape."
           :name "mermaid's wine glass"
           :type_name "algae"}
   :mushroom {:desc "A mushroom with a white stem and a long, brown cap that looks honeycombed."
              :name "morels mushroom"
              :type_name "mushroom"}
   :flower {:desc "A deep purple, orchid like flower. It's petals are arranged such that it looks like a bat and it has thin strands growing 
                    from its center that look like whiskers."
            :name "black bat flower"
            :type_name "flower"}
   :berries {:desc "Gem like berries in various shades of blue and purple. Just looking at them is mesmerizing."
             :name "porcelin berries"
             :type_name "berries"}
   :sword {:desc "A 3 foot blade with an intricate hilt, inscribed with the phrase 'with this sword victory is imminent'."
           :name "sword"
           :type_name "sword"}

   :boobytrap1 {:desc "You notice a vine-like pattern on the stones in front of you. Do you want to keep moving forward or throw a nearby stone? 
                       (Type 'move' to keep moving forward and 'throw' to throw the stone)"
                :name "poison gas"}
   :boobytrap2 {:desc "You are at a dead end. On the wall in front of you is the inscription, 'In case you forget,
                       tap 3 up and 4 to left'. Next to the words is a 9x9 grid of stones with a mark in the center. What
                       stone do you want to tap (Type 2 numbers no spaces in between, the first being the column and the second being the row.
                       Example, 11 would be the top left stone.)"
                :name "walls close in"}})

(def init-monsters
  {:charybdis {:desc "You get a glimpse of the source of the whirlpool and only become more horrified. There is a giant mouth sucking in
                      tons of ocean water. The gapping hole into the throat is surrounded on all sides by vicious, seaweed covered teeth,
                      bigger than your entire body. Your ship is getting pulled with the massive tides towards the monster's mouth."
               :name "charybdis"
               :riddle "A calm voice suddenly speaks in your head. 'I sail an ocean you'll never swim, and I voyage seas with white-cotton ease yet my hold is filled with water.
                        What am I?' You are slightly freaked out, but decide to answer anyways."
               :answer "cloud"
               :defeat "The bow in your hands starts to glow. Suddenly an arrow from your quiver shoots out into the now floating bow. The drawstring pulls back and 
                        the arrow flies into the center of the mouth of the beast. It makes a deafening howl before slowly sinking into the depths. The ocean slowly 
                        calms. You see a metal object resembling the hilt of a sword and a piece of algae slowly emerge from the water and glide towards you. (Type 
                        'examine hilt' to see the first item and 'examine algae' to see the second item; when done, type 'next' to go to the next location of your
                       quest)"}
   :giant_owl {:desc "You suddenly feel a faint breeze and look up. To your shock, a giant owl is flying straight towards you, lightning 
                      fast yet barely making a whisper of sound. Its large, sienna-brown wings span more than your height and its round 
                      face is dominated by wide, yellow eyes. The owl's beak is narrow and razor sharp and its talons glint like knives."
               :name "giant owl"
               :riddle "The voice speaks in your head again. 'High born, my touch is gentle, purest white is my lace. Silent is my kingdom, green is the color of my death.
                        What am I?'"
               :answer "snow"
               :defeat "You duck as the owl dives towards you, its claws aimed to cut you in half. As you turn to look at the owl, the 
                        bow in your hands glows again and autonomously shoots another of your arrows at the owl. The arrow pierces
                        the bird's heart and it drops like a stone. You narrowly avoid the body and look up to see two more objects
                        appear and start to float towards you. The first is another piece of metal, a horizontal bar. The second is
                        a mushroom. (Type 'examine crossguard' to see the first item and 'examine mushroom' to see the second; when done,
                        type 'next' to go to the next location of your quest)"}
   :griffin {:desc "The creature flaps its wings with mighty thumps. You see the sharpness of its eagles beak and talons. As it gets
                    closer and closer you see it's not just a massive eagle. The back half of the creature is a lion, with powerful hind legs.
                    It swoops down to approach you. The griffin circles you like a vulture, getting closer with each rotation. Soon, it is only a hair's breadth away from
                      you. You worriedly look down at your bow. You think it seems to be taking its time to react."
             :name "griffin"
             :riddle "You are about to start running when the voice speaks again. You breathe a sigh of relief. A thousand colored folds stretch 
                      toward the sky, atop a tender strand, rising from the land, 'til killed by a maiden's hand. What am I?"
             :answer "flower"
             :defeat "As you finish speaking, you duck to avoid the creature's sharp claws. The bow in your hand lights up and
                      shoots an arrow, striking the beast - you flinch as you hear the word 'griffin' speak in the voice that usually
                      asks you riddles - in its wing. The griffin falls like a stone, slamming into the sharp rocks to your left.
                      Two objects blink into existence, a shard of metal and a black flower. (Type 'examine middle' to see the first item and 
                      'examine flower' to see the second; when done, type 'next' to go to the next location of your quest)"}
   :chimera {:desc "A clack of sharp nails echoes through the barren mountain and you see a massive beast prowling towards you.
                    As it comes fully out from behind a stone ledge, you notice it has a lion-like body, yellow and furred,
                    with large paws tipped with the piercing claws you heard earlier. Towards the head, the fur gradually fades
                    to an off-white color. At the neck, instead of a lion's head, there is the head of a goat, with large curved horns 
                    and eerie yellow eyes with horizontal pupils. Large horns curve out from its skull ending in razor-sharp tips. The
                    beast swishes its scaly and green tail and you see the diamond-shaped head of a snake at the end. The serpent has
                    narrow, vertical pupils and you glimpse long, pointed fangs as it flicks its forked tongue."
             :name "chimera"
             :riddle "Once again, you hear the voice. 'I touch your face, I'm in your words. I'm lack of space and beloved of birds. What am I?'"
             :answer "air"
             :defeat "The snake on the beast - you hear the voice correct you with a calm 'chimera' - suddenly strikes, mouth agape.
                      You scramble backwards, while the bow once again leaves your hand and prepares to shoot. This time, three arrows
                      release from the bow, each one hitting one head. The chimera slowly collapses, dead. Two more items appear,
                      drifting towards you: a clump of berries and a sharp metal point. (Type 'examine berries' to see the first item and 
                      'examine point' to see the second; when done, type 'next' to go to the next location of your quest)"}
   :dark_sorcerer {:desc "You take in the dark sorcerer's features. He has white-blond hair tied into a small bun. His ice-blue eyes
                          glint coldly as he watches you. 'You knew I was coming?', you ask. 'Of course. I have been watching you
                          for a long time,' he replies. You are taken aback. 'Why?' He just smiles. It sends a chill down your spine.
                          'Do you really think you can defeat me?' he asks. Suddenly, he starts chanting, the words dark and ominous. A black
                          fog forms around him and starts creeping towards you."
                   :name "dark_sorcerer"
                   :riddle "A deep voice startles you. 'My life can be measured in hours. I serve by being devoured. Thin, I am quick. Fat, I am slow. Wind is my foe.
                            What am I?'"
                   :answer "candle"
                   :defeat "You wait for something to happen. When nothing does, you start to panic. The sorcerer looks amused, his eyes mocking
                            you. You swing the sword at the sorcerer. You feel the sword guide your hand and pierce the sorcerer in
                            the gut. His eyes widen, shocked. He falls to the floor. You hear him whisper something and crouch
                            down, worried he is starting another chant. Instead you hear him say, 'How does it feel to have killed your
                            father?'. You fall backwards, speechless. The sorcerer takes one last breath, then dies. You slowly stand up.
                            You can think about that another time. There is still work to do.
                            
                            You look around the study and remember the cauldron. As you walk towards it, you notice tools for brewing
                            potions: a mortar and pestle, a large stirring spoon, and glass vials lining the nearest table. You suddenly hear
                            the deep voice speak to you. 'Once you retreive me, I will help you brew the potion'. You realize the sword
                            is still in the dark sorcerer's body. You pull it out. The sword begins to instruct you. 'Wet the mermaid's wine
                            glass-'. You stare at it blankly. 'The algae,' it says. The sword continues. 'Wet the algae and put it in the
                            cauldron...' It continues to give you instructions until the potion is complete, now bubbling and a deep purple.
                            At the sword's direction, you pour the potion into the fire. You see a dark purple vapor drift up into the 
                            chimney. You leave the castle and see the smoke spread and drift as far as the eye can see. You sit down
                            on the ground, exhausted. Suddenly, a bright flash appears. The old man who started you on this
                            quest appears, smiling. 'It's nice to be able to move again. You have saved us all. We are forever grateful.' 
                            You talk for a few hours, then see a messenger hawk flying towards you. Inside is a missive from the
                            royal family, thanking you for your help and granting you land and title. You start walking towards your new
                            home, ready to get back to normal life.
                            
                            The end."}})

(def init-adventurer
  {:location :starting
   :inventory #{}
   :tick 0
   :seen #{}})

(def init-state
  {:rooms init-locations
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

(defn quit [state]
  (println "Goodbye!")
  (assoc state :done true))

(defn next_state [state]
  (cond (= (get-in state [:rooms (get-in state [:adventurer :location]) :expected_inventory]) (get-in state [:adventurer :inventory]))
        (assoc-in state [:adventurer :location] (get-in state [:rooms (-> state :adventurer :location) :next]))
        :else (do (println "Examine and take this locations items before moving on.")
                  state)))

(defn riddler
  [monster]
  (loop [run false]
    (println (str " " (get-in monster [:riddle])))
    (let [line (canonicalize (read-line))]
      (if (= line (mapv keyword [(get-in monster [:answer])]))
        (do
          (println "Correct!")
          (println (str " " (get-in monster [:defeat]))))

        (do
          (println "Incorrect. Try again.")
          (recur false))))))

(defn booby_trap_1 [state]
  (println (str " " (get-in state [:items :boobytrap1 :desc])))
  (let [line (canonicalize (read-line))]
    (cond
      (= line (mapv keyword [:throw])) (do 
                        (println "The bow's voice speaks again. 'Throw the stone at the block with the calla lily.' When you 
                                  hesitate, not knowing what a calla lily looks like, an image appears in your head. You
                                  jump, not liking how much access this bow has to your mind. A white, goblet-like flower
                                  appears, with flared, asymmetrical edges. You throw the stone at the matching stone.
                                  'Now you may move freely,' the bow says. Type 'next' to move deeper into the castle.")
                        state)
      (= line (mapv keyword [:move])) (do 
                       (println "You start walking forward. Immediately a thick gas envelops you. You start to choke. Your eyes water
                          and you feel black creeping into the edges of your vision. Your throat burns as you cough
                          uncontrollably. You feel the ground tilt underneath you. You hit a hard surface. Vaguely, you
                          realize you have fallen. You drift off. Your heart beats one last time.")
                       (quit state)))))


(defn booby_trap_2 [state]
  (println (str " " (get-in state [:items :boobytrap2 :desc])))
  (let [line (canonicalize (read-line))] 
    (cond
      (= line (mapv keyword [:12])) (do
                                        (println "As soon as you touch the stone, the blocks start to quiver. They to shift folding into each other,
                                                  until a large doorway appears in front of you revealing a dark, misty corridor beyond. You take a cautious step forward,
                                                  nothing happens. Type 'next' to keep moving forward.")
                                        state)
      :else (do
                (println "Immediatly after you press the stone, you hear a loud grinding noise. You look around and notice the walls slowly moving in
                          towards you. There is a loud thud behind you. You spin around, and see a massive stone wall has desended, blocking the hallway
                          you entered through. You search desperatly for another way out, and find none. The walls come closer and closer, speeding up as
                          they approach you. Soon they are touching you. You feel pressure start to build and brusies start to form. You feel sharp pain
                          from all around you. Everything starts to go dark, and you slowly lose conciousness drawing your last breath.")
                (quit state)))))

(defn status
  "Say where the adventurer is.  Give the long description on the first visit."
  [state]
  (let [location (get-in state [:adventurer :location])
        room (get-in state [:rooms location])]
    (cond
      (contains? (get-in state [:adventurer :seen]) location) state
      (= location :castle1) (do (println (str " " (:desc room)))
                                (booby_trap_1 state))
      (= location :castle2) (do (println (str " " (:desc room)))
                                (booby_trap_2 state))
      (= location :castle3) (do (println (str " " (:desc room))) 
                                (println)
                                (print (str " " (get-in state [:monsters (:monster room) :desc])))
                                (println)
                                (println)
                                (riddler (get-in state [:monsters (:monster room)]))
                                (quit state))
      :else
      (do (println (str " " (:desc room)))
          (when-not (nil? (:monster room))
            (println)
            (print (str " " (get-in state [:monsters (:monster room) :desc])))
            (println)
            (println)
            (riddler (get-in state [:monsters (:monster room)])))
          (println)
          (update-in state [:adventurer :seen] conj location)))))

(defn examine [state object]
  (let [obj (get-in state [:items (first object)])]
    (print (get-in obj [:name]))
    (println)
    (println (get-in obj [:desc]))
    (println (str "Type 'take " (get-in obj [:type_name]) "' to pick up the " (get-in obj [:name]))))
  state)

(defn game-drop [state object printing]
  (let [obj (get-in state [:items (first object)])]
    (when (true? printing)
      (print (get-in obj [:name]))
      (println " dropped")))
  (assoc-in state [:adventurer :inventory] (disj (-> state :adventurer :inventory) object)))

(defn game_take [state object]
  (let [obj (get-in state [:items (first object)])]
    (print (get-in obj [:name]))
    (println " taken")
    (if (= (get-in state [:items :point]) obj)
      (do
        (println "As you take the point of the sword you hear the calm voice of your bow 'You have found the final piece, now line them up
         on the ground, hilt to point.' You do as instructed. As you place the final piece the shards start to shake. Slowly
         they rise up hovering about a foot off the ground. Suddenly they shoot together and with a bang a sword appears, without even
         a crack to show it had once been in pieces.")
        (let [state (game-drop state [:hilt] false)
              state (game-drop state [:crossguard] false)
              state (game-drop state [:middle] false)]
          (game_take state [:sword])))
      (assoc-in state [:adventurer :inventory] (conj (-> state :adventurer :inventory) object)))))

(defn inventory [state]
  (doseq [item (get-in state [:adventurer :inventory])]
    (println (get-in state [:items (first item) :name]) " " (get-in state [:items (first item) :desc])))
  state)

;; # Dispatch

(defn respond
  "Given a state and a canonicalized command, carry it out and return the new state."
  [state command]

  (match command
    [:examine & args] (examine state args)
    [:take & args] (game_take state args)
    [:drop & args] (game-drop state args true)
    [:inventory] (inventory state)
    [:quit]        (quit state)
    [:next] (next_state state)

    :else          (do (println "I don't understand.") state)))

;; # Main loop

(defn -main
  "Initialize the adventure.  Run with `clojure -M:run`."
  [& args] 
  (loop [state init-state] 
    (let [state (status state)]
      (when-not (:done state)
      (let [_ (println "What do you want to do?")
             _ (print "> ")
             _ (flush)
             line (read-line)]
      (if (nil? line)                   ; end of input (Ctrl+D)
        (quit state)


        (let [new-state (respond state (canonicalize line))]

          (when-not (:done new-state)
            (recur (update-in new-state [:adventurer :tick] inc))))))))))

(-main)