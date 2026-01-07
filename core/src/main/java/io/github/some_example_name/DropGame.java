package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.awt.*;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class DropGame extends ApplicationAdapter {


    Sprite bucketSprite;
    Texture backgroundTexture;
    Texture bucketTexture;
    Texture dropTexture;
    Sound dropSound;
    Music music;

    SpriteBatch spriteBatch;
    FitViewport viewport;

    Vector2 touchPos;

    Array<Sprite> drops;

    float dropTimer;

    Rectangle bucketRectangle;
    Rectangle dropRectangle;

    @Override
    public void create() {

        backgroundTexture = new Texture("background.png");
        bucketTexture = new Texture("bucket.png");
        dropTexture = new Texture("drop.png");

        bucketSprite = new Sprite(bucketTexture);
        bucketSprite.setSize(1, 1);

        dropSound = Gdx.audio.newSound(Gdx.files.internal("drop.mp3"));
        music = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));

        spriteBatch = new SpriteBatch();
        viewport = new FitViewport(8, 5);

        touchPos = new Vector2();

        drops = new Array<>();

        music.setLooping(true);
        music.setVolume(.5f);
        music.play();

        bucketRectangle = new Rectangle();
        dropRectangle = new Rectangle();
    }

    @Override
    public void resize(int width, int height){
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        input();
        logic();
        draw();
    }

    private void input(){
        float speed = 4f;
        float delta = Gdx.graphics.getDeltaTime();

        if((Gdx.input.isKeyPressed(Keys.RIGHT) && Gdx.input.isKeyPressed(Keys.LEFT)) ||
            (Gdx.input.isKeyPressed(Keys.A) && Gdx.input.isKeyPressed(Keys.D))){
            bucketSprite.translateX(0f);
        }
        else if(Gdx.input.isKeyPressed(Keys.RIGHT)){
            bucketSprite.translateX(speed*delta);
        }
        else if(Gdx.input.isKeyPressed(Keys.LEFT)){
            bucketSprite.translateX(-speed*delta);
        }
        else if(Gdx.input.isKeyPressed(Keys.D)){
            bucketSprite.translateX(speed*delta);
        }
        else if(Gdx.input.isKeyPressed(Keys.A)){
            bucketSprite.translateX(-speed*delta);
        }

        if(Gdx.input.isTouched()){
            touchPos.set(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touchPos);
            bucketSprite.setCenterX(touchPos.x);
        }

    }

    private void logic(){
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();
        float delta = Gdx.graphics.getDeltaTime();
        float bucketHeight = bucketSprite.getHeight();
        float bucketWidth = bucketSprite.getWidth();

        bucketSprite.setX(MathUtils.clamp(bucketSprite.getX(), 0, worldWidth-bucketWidth));
        bucketRectangle.setRect(bucketSprite.getX(), bucketSprite.getY(), bucketWidth, bucketHeight);

        for(int i = drops.size - 1; i >=0; i--){
            Sprite drop = drops.get(i);
            float dropHeight = drop.getHeight();
            float dropWidth = drop.getWidth();

            drop.translateY(-2f*delta);
            dropRectangle.setRect(drop.getX(), drop.getY(), dropWidth, dropHeight);

            if(drop.getY() < -dropHeight){
                drops.removeIndex(i);
            }
            else if(dropRectangle.contains(bucketRectangle)){
                drops.removeIndex(i);
                dropSound.play();
            }
        }

        dropTimer += delta;
        if(dropTimer>1f){
            dropTimer = 0f;
            createDroplet();
        }
    }

    private void draw(){
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);

        spriteBatch.begin();

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        spriteBatch.draw(backgroundTexture, 0, 0, worldWidth, worldHeight);
        bucketSprite.draw(spriteBatch);

        // draw each sprite
        for (Sprite drop : drops) {
            drop.draw(spriteBatch);
        }


        spriteBatch.end();
    }

    private void createDroplet(){
        float dropWidth = 1f;
        float dropHeight = 1f;
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        Sprite drop = new Sprite(dropTexture);
        drop.setSize(dropWidth, dropHeight);
        drop.setX(MathUtils.random(0f, worldWidth - dropWidth));
        drop.setY(worldHeight);
        drops.add(drop);
    }

    @Override
    public void dispose() {
        backgroundTexture.dispose();
        dropSound.dispose();
        music.dispose();
        dropTexture.dispose();
        bucketTexture.dispose();
    }
}
