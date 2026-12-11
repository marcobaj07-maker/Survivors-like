# Decisions
Name: Marco Bajuyo

Twist: My added extra feature will be an upgrades panel that periodically appears on screen and pauses gameplay. It changes the available attack options for the user against the monsters. One test will check that choosing an upgrade switches player character art, attack type, and correctly updates to the second half of the level. Another will test the lightning attack to ensure that it only chains through zombies that are close to each other. And the last one will check that the fireball attack kills all zombies near where it hits.

## Roadmap
**Step**                                        | **Oracle**

1. Screen renders with player centered      | Eyes

2. Arrow keys move the player               | Run + Test

3. Monsters spawn on the edge of the screen | Eyes + run

4. Monsters chase the player & attack       | Eyes + Run + Test

5. Lose condition (all health lost)         | Run + Test

6. Victory condition (survive for set time) | Run + Test

7. 2nd monster type spawns, chases, attacks | Eyes + Run + Test

8. Title Screen                             | Eyes

9. Constant health status & time status     | Eyes + run

10. Level 1, 2, 3 (Easy, Medium, Hard)      | Eyes + run

11. Attack animation                        | Eyes + run

12. Upgrade panel appears & pauses gameplay | Eyes + run

13. Upgrade functions & gameplay resumes    | Eyes + Run + Test

14. Restart clears all saved data           | Eyes + run

## Requirements
**Requirement**                           | **Where to see it**

1. Title Screen                       | Immediately visible on run

2. Lose condition                     | Get hit 3 times by any monster or press X in game

3. Win condition                      | Survive for the time duration or press V in game

4. Restart                            | Restart button visible right after win or loss

5. Health bar & time bar              | Top right & top center, respectively

6. Playable character & world border  | Arrow keys move, cannot move off screen

7. Two kinds of monsters              | Zombies throughout all levels, skeletons at the end of 2 & all of 3.

8. Other objects that affect gameplay | 3 kinds of powerups that appear on screen (+1 health, speed, time slow), move onto the powerup to use it.

9. Art & animation                    | Zombies & skeletons are custom, custom attack animation (shoot fireball)

10. Twist                             | At 60s the game pauses, 3 upgrade choices appear. Select one to resume.

## Entries
### Entry 1 — Arrow Key Movement
Prompt(s):   Now add a KeyListener so that the w key moves the sprite forward, s moves it backward, a moves it left, and d moves it right.
Result: ACCEPTED, it made PixelSprite implement KeyListener, overrode the keyPressed, keyReleased, and keyTyped methods correctly (nothing in keyReleased or keyTyped), and used addKeyListener in GamePanel so that the sprite would receive the key presses when the panel is in focus and receives key presses.
Verified by: Ran Main.java and saw that the sprite moved correctly when I pressed W, A, S, and D
Went wrong:  nothing

### Entry 2 — Title Screen Functionality
Prompt(s):   Add a white title screen before the green one with the wizard sprite that in big text says Wizard on the Run. The text should be centered horizontally and slightly up. Add 3 buttons below the text, each on top of the other centered horizontally. The first button should say "Level 1" the second should say "Level 2" and the third should say "Level 3" but do not add any functionality to them yet. Change the JFrame title to Wizard on the Run
Result: ACCEPTED, it created a new file, TitlePanel.java, for the title JPanel. It added the title text and 3 buttons to the title JPanel.
Verified by: Ran Main.java and saw that the green game screen was replaced by the title screen. Pressing the buttons did nothing, as intended for now.
Went wrong:  spec gap - the wizard sprite was still visible behind the buttons. I didn't tell it that the wizard shouldn't be visible yet. I told it that the wizard was still visible and shouldn't be visible until the game screen, it removed the sprite from TitlePanel and updated references to TitlePanel in Main.java accordingly, so I accepted. Re-ran: wizard no longer visible.

### Entry 3 — Adding Projectile Attacks on Click
Prompt(s):   Now once the game screen is up, make it so that clicking any spot on the game screen makes the wizard shoot a projectile sprite using WizardBasicAttack.png towards the position of the click from where the wizard is. The attack sprite should continue until it reaches the edge of the screen, then disappear. Each click should shoot an attack, there shouldn't be any forced delay.
Result: ACCEPTED, it added a ProjectileSprite.java class for sprites that will be projectiles. In ProjectileSprite it takes the start and end position and makes methods for moving, drawing, and deleting the sprite. It added a MouseListener to GamePanel so that clicks are registered, and the click position is used for the target position of the projectiles.
Verified by: I ran Main.java, made sure WASD and clicking outside of the buttons still did nothing on the title screen, clicked the Level 1 button to pull up the game screen, and saw that moving around and clicking to shoot projectiles worked, both separately and simultaneously. I watched the projectiles move to the mouse click and disappear when they hit the edge of the screen.
Went wrong: Spec gap - Clicking while moving the mouse didn't register attacks. I told it this, and it correctly diagnosed the problem as the requirement of a press-and-release at the same mouse position for a projectile to be fired. It changed it to be only a press to shoot a projectile, and I accepted. Re-ran: all clicks shoot a projectile

### Entry 4 — Zombies Spawn & Chase
Prompt(s):   Use the zombie.gif to make a zombie sprite that, once the game screen is up, spawns somewhere random on the edge of the screen every 10 seconds. Each zombie should start chasing the player after spawning, moving at a rate of 5px/sec.
Result: REJECTED, the multi-frame zombie.gif file wasn't showing the animation. I told zoo "zombie.gif is an animated gif, but the sprite isn't animated," and it proceeded to incorrectly rewrite the ZombieSprite.java file in an attempt to make it play the animation.
Verified by: At first ran the file to see it not animated, then after saying the sprite wasn't animated and letting zoo edit the file saw several compilation bugs and errors.
Went wrong: Knowledge gap/spec gap - I reverted all changes back to the point before zombies were even mentioned to be added. Reprompted: Use zombie.gif, an animated gif with several frames, to make animated zombie sprites spawn randomly around the edges of the screen every 7 seconds and chase the player at 20% of the projectile speed. The zombies should be 20% larger than the player sprite. All edits looked good, cleaner than the first try, so I re-ran and the zombies are animated and chase as they should, however they start the spawn timer on the title screen and pile up until the game screen is started. I told zoo this, and it correctly diagnosed and fixed the problem. Re-ran: works as intended.

### Entry 5 — Zombies Attack & Lose Condition
Prompt(s):   Implement a 3 life system where zombies colliding with the player at the same resized collision box as the projectile & zombie collision check removes a life, and losing all 3 lives ends all game screen functionality, removes all sprites, and pulls up the endPanel with the background color #8B0000. The lives should be shown on the game screen as 3 hearts side by side in the top right using heart.png, and when a life is lost a heart.png should be replaced by a lostHeart.png left to right as hearts are lost.
Result:      ACCEPTED, it implemented the life counter & pngs correctly, and added a collision check between the player & zombies. When all 3 lives are lost, the game functionality does end and nothing but a red screen is visible (placeholder right now).
Verified by: Ran Main.java and played the game, saw the lives update to lost lives when the zombies got me, and saw the screen go red when all 3 lives were lost. No clicking or WASD input did anything at that point, which is what is intended right now.
Went wrong:  nothing

### Entry 6 — Win & Lose Screens are functional
Prompt(s):   Add a title screen and retry level button to both ending screens of the game, win or lose. The title screen button should pull up the title screen and keep all sprites and game functionality off like it is upon first running, and the retry level button should restart the level as if the user had just pressed the Level button on the title screen.
Result:      ACCEPTED, it made resetGame() and startLevel() functions that are called on first play and repeatedly whenever the corresponding buttons are pressed, so the game is infinitely loopable now. The lose screen and win screen now both show Restart Level, a button that calls resetGame(), and Title Screen, a button that pulls the title screen panel to the front.
Verified by: I ran the game, played it until win and pressed Title Screen to confirm it works and no input aside from clicking the buttons on that title screen does anything, then played until win and pressed Restart Level to confirm that full game functionality was maintained as if playing the level for the first time, then did the same thing while losing to confirm both win and lose screens work for both options.
Went wrong:  nothing

### Entry 7 — Player Upgrades
Prompt(s):   At the 60 second mark in each level the game should pause, saving each sprite where it is and temporarily stopping all game functionality including player attacking & movement, zombie spawning & movement, and timer updates. A white translucent panel should be placed over the game screen, so that it's still mostly visible but you can tell that the game is paused right now. This translucent screen should have text at the top centered horizontally saying "Choose your upgrade" and 3 buttons centered vertically, left to right saying "Fireball" "Lightning" and "Shield". Pressing one of the buttons should switch the player sprite to the respective animated gif, playing the animation constantly, and switch the player's attack to the respective attack png. Fireball attacks should, on contact with a zombie, cause all zombies in a radius of 30 pixels to die. Lightning attacks should chain from zombie to zombie when a zombie is within 15 pixels of one that got hit by lightning. Shield attacks should give the player a 50% chance to not lose a heart upon getting hit, as well as slow zombies by 50% in a 100 pixel radius. Pressing any of the upgrade buttons should return all game functionality and remove the translucent screen.
Result:      ACCEPTED, it added an OverlayLayout for the upgrades screen when the timer hit 60 seconds, added each of the pngs and gifs for the specialized attacks and support for the animated gifs in GamePanel so that they continuously loop. It implemented the shield's slow down, fireball's AOE, and lightning's chain.
Verified by: Ran Main.java and played the game all the way through for each level, verifying that each upgrade worked as intended for each level. I saw several zombies die with fireball, a chain of zombies die with lightning, and slower zombies with shield.
Went wrong:  nothing
