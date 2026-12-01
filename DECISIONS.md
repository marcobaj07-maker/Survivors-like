# Decisions
Name: Marco Bajuyo

Twist: My added extra feature will be an upgrades panel that periodically appears on screen and pauses gameplay. It changes the available attack options for the user against the monsters. Its tests will check that while the upgrades panel is up all other gameplay stops (keypresses will do nothing and neither the user nor monsters will move or attack), the selected upgrade is actually applied and is useable, and gameplay resumes as normal after the upgrade is selected.

## Roadmap
**Step**                                        | **Oracle**

1. Screen renders with player centered      | Eyes

2. Arrow keys move the player               | Eyes + run

3. Monsters spawn on the edge of the screen | Eyes + run

4. Monsters chase the player & attack       | Eyes + run

5. Lose condition (all health lost)         | Eyes + run

6. Victory condition (survive for set time) | Eyes + run

7. 2nd monster type spawns, chases, attacks | Eyes + run

8. Title Screen                             | Eyes

9. Constant health status & time status     | Eyes + run

10. Easy, Medium, and Hard Difficulty       | Test + run

11. Attack animation                        | Eyes + run

12. Upgrade panel appears & pauses gameplay | Eyes + run + test

13. Upgrade functions & gameplay resumes    | Eyes + run + test

14. Restart clears all saved data           | Eyes + run

## Requirements
**Requirement**                           | **Where to see it**

1. Title Screen                       | Immediately visible on run

2. Lose condition                     | Get hit 3 times by any monster

3. Win condition                      | Survive for the time duration or press V

4. Restart                            | Restart button visible right after win or loss

5. Health bar & time bar              | Top right & top center, respectively

6. Playable character & world border  | Arrow keys move, cannot move off screen

7. Two kinds of monsters              | Zombies at the start of levels 1 & 2, skeletons at the end of 2 & all of 3.

8. Other objects that affect gameplay | 3 kinds of powerups that appear on screen, move onto the powerup to use it.

9. Art & animation                    | Zombies & skeletons are custom, custom attack animation (shoot fireball)

10. Twist                             | Every 30s the game pauses, 3 upgrade choices appear. Select one to resume.

## Entries
### Entry 1 — Arrow Key Movement
Prompt(s):   Now add a KeyListener so that the w key moves the sprite forward, s moves it backward, a moves it left, and d moves it right.
Result:      ACCEPTED, it made PixelSprite implement KeyListener, overrode the keyPressed, keyReleased, and keyTyped methods correctly (nothing in keyReleased or keyTyped), and used addKeyListener in GamePanel so that the sprite would receive the key presses when the panel is in focus and receives key presses.
Verified by: Ran main.java and saw that the sprite moved correctly when I pressed W, A, S, and D
Went wrong:  nothing

### Entry 2 — <step name>
Prompt(s):   what I asked (paste the key prompt, or summarize)
Result:      ACCEPTED or REJECTED. What the diff changed, in 1–2 lines
Verified by: what I actually did (ran java Main.java, pressed the
             keys, ran the test, watched the window) and what I saw
Went wrong:  nothing / scaffold flake / spec gap / knowledge gap /
             capability limit. What you did next. 

### Entry 3 — <step name>
Prompt(s):   what I asked (paste the key prompt, or summarize)
Result:      ACCEPTED or REJECTED. What the diff changed, in 1–2 lines
Verified by: what I actually did (ran java Main.java, pressed the
             keys, ran the test, watched the window) and what I saw
Went wrong:  nothing / scaffold flake / spec gap / knowledge gap /
             capability limit. What you did next. 

### Entry 4 — <step name>
Prompt(s):   what I asked (paste the key prompt, or summarize)
Result:      ACCEPTED or REJECTED. What the diff changed, in 1–2 lines
Verified by: what I actually did (ran java Main.java, pressed the
             keys, ran the test, watched the window) and what I saw
Went wrong:  nothing / scaffold flake / spec gap / knowledge gap /
             capability limit. What you did next. 

### Entry 5 — <step name>
Prompt(s):   what I asked (paste the key prompt, or summarize)
Result:      ACCEPTED or REJECTED. What the diff changed, in 1–2 lines
Verified by: what I actually did (ran java Main.java, pressed the
             keys, ran the test, watched the window) and what I saw
Went wrong:  nothing / scaffold flake / spec gap / knowledge gap /
             capability limit. What you did next. 

### Entry 6 — <step name>
Prompt(s):   what I asked (paste the key prompt, or summarize)
Result:      ACCEPTED or REJECTED. What the diff changed, in 1–2 lines
Verified by: what I actually did (ran java Main.java, pressed the
             keys, ran the test, watched the window) and what I saw
Went wrong:  nothing / scaffold flake / spec gap / knowledge gap /
             capability limit. What you did next. 

### Entry 7 — <step name>
Prompt(s):   what I asked (paste the key prompt, or summarize)
Result:      ACCEPTED or REJECTED. What the diff changed, in 1–2 lines
Verified by: what I actually did (ran java Main.java, pressed the
             keys, ran the test, watched the window) and what I saw
Went wrong:  nothing / scaffold flake / spec gap / knowledge gap /
             capability limit. What you did next. 
