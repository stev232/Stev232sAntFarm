package io.github.stev232sAntFarmSimulator;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class AntFarmSimulator extends Game {
	public ScreenViewport viewport;
	public SpriteBatch batch;

    // final AntFarmSimulatorBasic basicGame;
    // final AntsOnAMission advancedGame;

    @Override
    public void create() {
		  batch = new SpriteBatch();
		  this.setScreen(new AntFarmSimulatorMenu(this));
    }

    public void render() {
      super.render();
    }

    public void dispose() {
      batch.dispose();
    }
}
