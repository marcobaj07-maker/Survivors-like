# Reflection
The prompt: Use the zombie.gif to make a zombie sprite that, once the game screen is up, spawns somewhere random on the edge of the screen every 10 seconds. Each zombie should start chasing the player after spawning, moving at a rate of 5px/sec.

This was intended to add the very first enemy type to the game. Zombie.gif is an animated gif with several frames.

Key excerpt (this was the main problem, all other edits were fine):
public ZombieSprite(String filename, double startX, double startY) {
        BufferedImage img = null;
        try {
            img = ImageIO.read(new File(filename));
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.image = img;

I verified by running Main.java and watching the zombies spawn. The failure was that the zombies were not animated, which happened because BufferedImage only takes the first frame of animated gifs when it is written as shown in the excerpt. None of the subsequent frames of zombie.gif were used by the code. I recovered by reverting all changes done by this task and starting a new task where I specified in the prompt that zombie.gif was an animated gif with several frames, and while in game the animation should be constantly looping.

Next time, I'll fully explain what each of the relevant files are that I want the agent to work with. This leaves nothing for the agent to speculate about, and more knowledge leads to a more precise output. Also, while the size of the prompt wasn't an issue here, in the future I'll likely split a task like this into two or three separate ones so that if there is an issue I'd know exactly what it's about, since only one thing was changed or added at a time.