package io.github.stev232sAntFarmSimulator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class AntFarmSimulatorBasic implements Screen {

    final AntFarmSimulator game;

    private Viewport viewport;
    static final int WORLD_WIDTH = 100 - 4;
    static final int WORLD_HEIGHT = 100 - 4;
    private float timeSeconds = 0f;
    private float period = 1f;
    private int x = 50;
    private int y = 96;
    private int movementX;
    private int movementY;
    private int direction;
    private int zoom = 0;

    private OrthographicCamera cam;
    private SpriteBatch batch;
    private boolean[][] path = new boolean[100][100];
    private Sprite mapSprite = new Sprite(new Texture(Gdx.files.internal("Background.png")));
    private Sprite antSprite = new Sprite(new Texture(Gdx.files.internal("AntSprite.png")));
    private Sprite pathLight = new Sprite(new Texture(Gdx.files.internal("BrownPixel.png")));
    private Sprite pathDark = new Sprite(new Texture(Gdx.files.internal("DarkBrownPixel.png")));
    private float rotationSpeed;

    public AntFarmSimulatorBasic(final AntFarmSimulator game) {
        this.game = game;
    }

    public void gameStart() {
        mapSprite.setPosition(2, 2);
        mapSprite.setSize(WORLD_WIDTH, WORLD_HEIGHT);

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        // Constructs a new OrthographicCamera, using the given viewport width and height
        // Height is multiplied by aspect ratio.
        cam = new OrthographicCamera(30, 30 * (h / w));

        cam.position.set(50, 73, 0);
        cam.zoom += 2;
        cam.update();

        antSprite.setPosition(x, y);
        path[x][y] = true;
        antSprite.setSize(1f, 1f);
        pathDark.setSize(1f, 1f);

        batch = new SpriteBatch();
    }

    @Override
    public void show() {
        gameStart();
    }

    @Override
    public void render(float delta) {
        handleInput();
        cam.update();
        batch.setProjectionMatrix(cam.combined);

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        mapSprite.draw(batch);
        timeSeconds += Gdx.graphics.getRawDeltaTime();
        if (timeSeconds > period) {
            timeSeconds -= period;
            handleMovement();
        }
        for (int x = 0; x < 99; x++) {
            for (int y = 0; y < 99; y++) {
                if (path[x][y]) {
                    batch.draw(pathDark, x, y);
                }
            }
        }
        antSprite.setOriginCenter();
        antSprite.setPosition(x, y);
        antSprite.draw(batch);
        batch.end();
    }

    private void handleMovement() {
        direction = MathUtils.random.nextInt(2);
        if (direction == 0) {
            movementX = MathUtils.random.nextInt(2);
            if (movementX == 0) {
                if (x != 97) {
                    x++;
                }
            } else {
                if (x != 2) {
                    x--;
                }
            }
        } else {
            movementY = MathUtils.random.nextInt(2);
            if (movementY == 0) {
                if (y != 97) {
                    y++;
                }
            } else {
                if (y != 2) {
                    y--;
                }
            }
        }
        path[x][y] = true;
        if (direction == 0) {
            if (movementX == 0) {
                antSprite.setRotation(270f);
            } else {
                antSprite.setRotation(90f);
            }
        } else {
            if (movementY == 0) {
                antSprite.setRotation(0f);
            } else {
                antSprite.setRotation(180f);
            }
        }
    }

    private void handleInput() {
        if (Gdx.input.isKeyPressed(Input.Keys.E)) {
            cam.zoom += 0.015;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.Q)) {
            cam.zoom -= 0.015;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            cam.translate(-1, 0, 0);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            cam.translate(1, 0, 0);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            cam.translate(0, -1, 0);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            cam.translate(0, 1, 0);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new AntFarmSimulatorMenu(game));
        }

        cam.zoom = MathUtils.clamp(cam.zoom, 0.1f, 100 / cam.viewportWidth);

        float effectiveViewportWidth = cam.viewportWidth * cam.zoom;
        float effectiveViewportHeight = cam.viewportHeight * cam.zoom;

        cam.position.x = MathUtils.clamp(cam.position.x, effectiveViewportWidth / 2f, 100 - effectiveViewportWidth / 2f);
        cam.position.y = MathUtils.clamp(cam.position.y, effectiveViewportHeight / 2f, 100 - effectiveViewportHeight / 2f);
    }

    @Override
    public void resize(int width, int height) {
        cam.viewportWidth = 30f;
        cam.viewportHeight = 30f * height / width;
        cam.update();
    }

    @Override
    public void hide() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void dispose() {
        mapSprite.getTexture().dispose();
        batch.dispose();
    }

    @Override
    public void pause() {
    }
}
