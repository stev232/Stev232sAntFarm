package io.github.stev232sAntFarmSimulator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class AntsOnAMission implements Screen {

    final AntFarmSimulator game;
    private Stage stage;
    static final int WORLD_WIDTH = 100 - 4;
    static final int WORLD_HEIGHT = 100 - 4;
    private float timeSeconds = 0f;
    private float period = 1f;
    private int movementX;
    private int movementY;
    private int direction;

    private OrthographicCamera cam;
    private SpriteBatch batch;
    // private BitmapFont font;
    private boolean[][] path = new boolean[100][100];
    private boolean[][] items = new boolean[100][100];
    private Sprite mapSprite;
    private Sprite antSprite;
    private Sprite pathLight;
    private Sprite pathDark;
    private Sprite[] bronze;
    private Sprite[] silver;
    private Sprite[] gold;
    private Sprite[] diamond;
    private float rotationSpeed;
    private Ant antObj;
    private Label.LabelStyle titleStyle;

    private Label title;
    private Label labelBronze;
    private Label labelSilver;
    private Label labelGold;
    private Label labelDiamond;

    public AntsOnAMission(final AntFarmSimulator game) {
        this.game = game;
        antObj = new Ant(50, 96);
        stage = new Stage(new ScreenViewport());
        int Help_Guides = 7;
        int row_height = Gdx.graphics.getWidth() / 18;
        int col_width = Gdx.graphics.getWidth() / 7;
        addBackgroundGuide(Help_Guides);

        titleStyle = new Label.LabelStyle();
        BitmapFont myFont = new BitmapFont();
        titleStyle.font = myFont;
        titleStyle.fontColor = Color.WHITE;

        title = new Label("Ant Score!", titleStyle);
        labelBronze = new Label("Bronze Kettles Collected: " + antObj.getBronze(), titleStyle);
        labelSilver = new Label("Silver Spoons Collected: " + antObj.getSilver(), titleStyle);
        labelGold = new Label("Gold Nuggets Collected: " + antObj.getGold(), titleStyle);
        labelDiamond = new Label("Diamonds Collected: " + antObj.getDiamond(), titleStyle);

        title.setSize(Gdx.graphics.getWidth() / 2, row_height);
        labelBronze.setSize(Gdx.graphics.getWidth() / 2, row_height);
        labelSilver.setSize(Gdx.graphics.getWidth() / 2, row_height);
        labelGold.setSize(Gdx.graphics.getWidth() / 2, row_height);
        labelDiamond.setSize(Gdx.graphics.getWidth() / 2, row_height);

        title.setPosition(15, Gdx.graphics.getHeight() - row_height * 1);
        labelBronze.setPosition(15, Gdx.graphics.getHeight() - row_height * 2);
        labelSilver.setPosition(15, Gdx.graphics.getHeight() - row_height * 3);
        labelGold.setPosition(15, Gdx.graphics.getHeight() - row_height * 4);
        labelDiamond.setPosition(15, Gdx.graphics.getHeight() - row_height * 5);

        title.setAlignment(Align.left);
        labelBronze.setAlignment(Align.left);
        labelSilver.setAlignment(Align.left);
        labelGold.setAlignment(Align.left);
        labelDiamond.setAlignment(Align.left);

        stage.addActor(title);
        stage.addActor(labelBronze);
        stage.addActor(labelSilver);
        stage.addActor(labelGold);
        stage.addActor(labelDiamond);

        handleWorldBuild();
        mapSprite = new Sprite(new Texture(Gdx.files.internal("Background.png")));
        antSprite = new Sprite(new Texture(Gdx.files.internal("AntSprite.png")));
        pathDark = new Sprite(new Texture(Gdx.files.internal("DarkBrownPixel.png")));
        pathLight = new Sprite(new Texture(Gdx.files.internal("BrownPixel.png")));

        mapSprite.setPosition(2, 2);
        mapSprite.setSize(WORLD_WIDTH, WORLD_HEIGHT);

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        // Constructs a new OrthographicCamera, using the given viewport width and height
        // Height is multiplied by aspect ratio.
        cam = new OrthographicCamera(30, 30 * (h / w));

        cam.position.set(50, 97, 0);
        cam.update();

        antSprite.setPosition(antObj.getX(), antObj.getY());
        path[antObj.getX()][antObj.getY()] = true;
        antSprite.setSize(1f, 1f);
        pathDark.setSize(1f, 1f);

        batch = new SpriteBatch();
    }

    @Override
    public void show() {

    }

    public void addBackgroundGuide(int columns) {
        Texture texture = new Texture(Gdx.files.internal("background.png"));
        texture.setWrap(Texture.TextureWrap.MirroredRepeat, Texture.TextureWrap.MirroredRepeat);

        TextureRegion textureRegion = new TextureRegion(texture);
        textureRegion.setRegion(0, 0, texture.getWidth() * columns, texture.getWidth() * columns);
        Image background = new Image(textureRegion);
        background.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getWidth());
        background.setPosition(0, Gdx.graphics.getHeight() - background.getHeight());
        stage.addActor(background);
    }

    @Override
    public void render(float delta) {
        update();
        batch.end();
        stage.act();
        stage.draw();
    }

    public void update() {
        int generateBronze = 0;
        int generateSilver = 0;
        int generateGold = 0;
        int generateDiamond = 0;
        handleInput();
        cam.update();
        batch.setProjectionMatrix(cam.combined);

        Gdx.gl.glClearColor(0, 0, 0, 254);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        mapSprite.draw(batch);

        timeSeconds += Gdx.graphics.getRawDeltaTime();
        if (timeSeconds > period) {
            timeSeconds -= period;
            handleMovement();
        }

        if (items[antObj.getX()][antObj.getY()]) {
            items[antObj.getX()][antObj.getY()] = false;
            if (antObj.getY() > 54 && antObj.getY() < 95) {
                //Found Bronze
                antObj.incrementBronze();
                labelBronze.setText("Bronze Kettles Collected: " + antObj.getBronze());
            } else if (antObj.getY() > 28 && antObj.getY() < 55) {
                //Found Silver
                antObj.incrementSilver();
                labelSilver.setText("Silver Spoons Collected: " + antObj.getSilver());
            } else if (antObj.getY() > 11 && antObj.getY() < 29) {
                //Found Gold
                antObj.incrementGold();
                labelGold.setText("Gold Nuggets Collected: " + antObj.getGold());
            } else if (antObj.getY() > 1 && antObj.getY() < 12) {
                //Found Diamond
                antObj.incrementDiamond();
                labelDiamond.setText("Diamonds Collected: " + antObj.getDiamond());
            }
        }

        for (int x = 0; x < 99; x++) {
            for (int y = 0; y < 99; y++) {
                if (path[x][y]) {
                    batch.draw(pathDark, x, y);
                }
                if (items[x][y]) {
                    if (y > 54 && y < 95) {
                        //Set Position for Bronze
                        bronze[generateBronze].setOriginCenter();
                        bronze[generateBronze].setPosition(x, y);
                        bronze[generateBronze].draw(batch);
                        generateBronze++;
                    } else if (y > 28 && y < 55) {
                        //Set Position for Silver
                        silver[generateSilver].setOriginCenter();
                        silver[generateSilver].setPosition(x, y);
                        silver[generateSilver].draw(batch);
                        generateSilver++;
                    } else if (y > 11 && y < 29) {
                        //Set Position for Gold
                        gold[generateGold].setOriginCenter();
                        gold[generateGold].setPosition(x, y);
                        gold[generateGold].draw(batch);
                        generateGold++;
                    } else if (y > 1 && y < 12) {
                        //Set Position for Diamond
                        diamond[generateDiamond].setOriginCenter();
                        diamond[generateDiamond].setPosition(x, y);
                        diamond[generateDiamond].draw(batch);
                        generateDiamond++;
                    }
                }
            }
        }

        antSprite.draw(batch);

    }

    private void handleWorldBuild() {
        int bronzeCounter = 0;
        int silverCounter = 0;
        int goldCounter = 0;
        int diamondCounter = 0;
        int chance;
        for (int x = 0; x < 99; x++) {
            for (int y = 0; y < 99; y++) {
                if (path[x][y]) {
                    path[x][y] = false;
                }

                if (x > 2 && x < 97) {
                    if (y > 54 && y < 95) {
                        //random number generator for Bronze items
                        chance = MathUtils.random.nextInt(6);
                        if (chance == 0) {
                            items[x][y] = true;
                            bronzeCounter++;
                        } else {
                            items[x][y] = false;
                        }
                    } else if (y > 28 && y < 55) {
                        //random number generator for Silver items
                        chance = MathUtils.random.nextInt(8);
                        if (chance == 0) {
                            items[x][y] = true;
                            silverCounter++;
                        } else {
                            items[x][y] = false;
                        }
                    } else if (y > 11 && y < 29) {
                        //random number generator for Gold items
                        chance = MathUtils.random.nextInt(9);
                        if (chance == 0) {
                            items[x][y] = true;
                            goldCounter++;
                        } else {
                            items[x][y] = false;
                        }

                    } else if (y > 1 && y < 12) {
                        //random number generator for Diamond items
                        chance = MathUtils.random.nextInt(10);
                        if (chance == 0) {
                            items[x][y] = true;
                            diamondCounter++;
                        } else {
                            items[x][y] = false;
                        }
                    } else {
                        items[x][y] = false;
                    }
                } else {
                    items[x][y] = false;
                }
            }
        }
        bronze = new Sprite[bronzeCounter];
        silver = new Sprite[silverCounter];
        gold = new Sprite[goldCounter];
        diamond = new Sprite[diamondCounter];

        for (int x = 0; x < bronzeCounter; x++) {
            bronze[x] = new Sprite(new Texture(Gdx.files.internal("Teapot.png")));
            bronze[x].setSize(1f, 1f);
        }

        for (int x = 0; x < silverCounter; x++) {
            silver[x] = new Sprite(new Texture(Gdx.files.internal("Spoon.png")));
            silver[x].setSize(1f, 1f);
        }

        for (int x = 0; x < goldCounter; x++) {
            gold[x] = new Sprite(new Texture(Gdx.files.internal("GoldNugget.png")));
            gold[x].setSize(1f, 1f);
        }

        for (int x = 0; x < diamondCounter; x++) {
            diamond[x] = new Sprite(new Texture(Gdx.files.internal("Diamond.png")));
            diamond[x].setSize(1f, 1f);
        }
    }

    private void handleMovement() {
        direction = MathUtils.random.nextInt(2);
        if (direction == 0) {
            movementX = MathUtils.random.nextInt(2);
            if (movementX == 0) {
                if (antObj.getX() != 97) {
                    antObj.xIncrement();
                }
            } else {
                if (antObj.getX() != 2) {
                    antObj.xDecrement();
                }
            }
        } else {
            movementY = MathUtils.random.nextInt(2);
            if (movementY == 0) {
                if (antObj.getY() != 97) {
                    antObj.yIncrement();
                }
            } else {
                if (antObj.getY() != 2) {
                    antObj.yDecrement();
                }
            }
        }
        path[antObj.getX()][antObj.getY()] = true;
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

        antSprite.setOriginCenter();
        antSprite.setPosition(antObj.getX(), antObj.getY());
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
