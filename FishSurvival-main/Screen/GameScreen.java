// package Screen; c
// import Object.*; c
// import Object.Character;
// import java.awt.*;
// import java.awt.event.KeyAdapter;
// import java.awt.event.KeyEvent;
// import java.util.*;
// import javax.swing.ImageIcon;

// public class GameScreen extends Screen{
//     private Character character;
//     private CharacterType Player;
//     private ArrayList<Pipe> pipes;
//     private Score score;
//     private boolean paused;
//     private Button puaseButton;
//     private Button resumeButton;
//     private Button menuButton;
//     private Image backgroundImg;
//     private String playerName;
//     private boolean alive ;

//     private PipeManager pipeManager;

//     GameScreen(App app, String playerName, CharacterType player) {
//         super(app);
//         this.Player = player;
//         this.playerName = playerName;
//         score = new Score(playerName);

//         int startX = 100;
//         int startY = 340;
//         character = new Character(startX, startY, player);
//         setFocusable(true);
//         requestFocusInWindow();
//         addKeyListener(new KeyAdapter() {
//             @Override
//         public void keyPressed(KeyEvent e) {
//             handleInput(e);
//         }
//         });
//         setLayout(null);
//         pipeManager = new PipeManager(Theme.TopPipe_Sea.pic(), Theme.BottomPipe_Sea.pic());
        
//         if (character.isAlive()==false) {
//             app.setScreen(new GameOverScreen(app, 0, 0, null, playerName, Player));
            
//         }
      
//     }

//     public void spawnPipe(){
//         pipeManager.spawnPipe();

//     }
//     public void render(Graphics g){
//         // This should call draw(g) or be removed if draw() handles rendering
//         draw(g);
//     }
//     public void pausegame(){
//         // Stop game timer/loop here
//         this.paused = true;
//     }
//     public void resumeGame(){
//         // Resume game timer/loop here
//         this.paused = false;
//     }
//     public boolean GameOver(){
//             return !character.isAlive();

//     }
//     public void update(){
       
//             if (!paused && character != null && character.isAlive()) {
//                 // อัพเดตตำแหน่งตัวละคร
//                 character.update();
//             }

//             // ขยับท่อ
//             pipeManager.movePipes();

//         // ตรวจชน
//         Rectangle birdRect = character.getBounds();
//         if (pipeManager.checkCollision(birdRect)) {
//             character.setAlive(false); // GameOver
//         }

//         if (pipeManager.getPipes().isEmpty() || pipeManager.getPipes().get(pipeManager.getPipes().size() - 1).getX() < getWidth() - 200) {
//             pipeManager.spawnPipe();
//         }
//             // ถ้า character ตาย -> ไปหน้า GameOverScreen
//             if (character != null && !character.isAlive()) {
//                 app.setScreen(new GameOverScreen(app, 0, 0, null, playerName, Player));
//             }
//         } 
        

//     @Override
//     protected void initial() {
//         backgroundImg = new ImageIcon(getClass().getResource("/Asset/Sea.png")).getImage();

//         setLayout(null);
//         if (character.isAlive()==false) {
//             app.setScreen(new GameOverScreen(app, 0, 0, null, playerName, Player));
            
//         }
//     }

//     @Override
//     public void draw(Graphics g) {
//         if (backgroundImg != null) {
//             g.drawImage(backgroundImg, 0, 0, getWidth(), getHeight(), null);
//         }
//         if (character != null) {
//             character.draw(g);
//         }
//     }

//     @Override
//     public void handleInput(KeyEvent e) {
//         if (e.getKeyCode() == KeyEvent.VK_SPACE) {
//             if (!paused&&character.isAlive()) {
//                 character.jump();
//             }
//         }
//     }

// }

package Screen;

import Lib.GameLogic;
import Object.*;
import Object.Character;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import javax.swing.ImageIcon;

public class GameScreen extends Screen{
    private GameLogic logic;
    private Character character;
    private CharacterType Player;
    private ArrayList<Pipe> pipes;
    private Score score;
    private boolean paused;
    private Button puaseButton;
    private Button resumeButton;
    private Button menuButton;
    private Image backgroundImg;
    private String playerName;
    private boolean alive ;
    private PipeManager pipeManager;
    private int finalScore;
    

    public GameScreen(App app, String playerName, CharacterType player, int  finalScore){
        super(app);
        this.Player = player;
        this.playerName = playerName;
        this.finalScore = finalScore;
        pipes = new ArrayList<>();
        score = new Score(playerName);
        for (Pipe pipe : pipes) {
            // ตรวจสอบว่าท่อนี้ยังไม่ถูกผ่านและตัวละครข้ามมันแล้ว
            if (!pipe.isPassed() && character.getX() > pipe.getX() + pipe.getWidth()) {
                score.increment();       // เพิ่มคะแนน
                pipe.setPassed(true);    // ป้องกันการนับซ้ำ
            }
        }

        int startX = 100;
        int startY = 340;
        
        Image bg = new ImageIcon(getClass().getResource("/Asset/Sea.png")).getImage();
        logic = new GameLogic(player, bg);

        this.character = logic.getCharacter();

        setFocusable(true);
        requestFocusInWindow();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleInput(e);
            }
        });
    
        setLayout(null);
        //pipeManager = new PipeManager(Theme.seaTheme.pic());

        initial();
        
         if (character.isAlive()==false) {
             app.setScreen(new GameOverScreen(app, 0, 0, null, playerName, Player));
            
         }
    }
    public void spawnPipe(){
        pipeManager.spawnPipe();
    }

    public void pausegame(){
               // Stop game timer/loop here
                 this.paused = true;
             }
             public void resumeGame(){
                // Resume game timer/loop here
             this.paused = false;
             }

    @Override
    protected void initial() {
        setLayout(null);
        if (character == null && logic != null) {
            this.character = logic.getCharacter();
        }
        if (character != null) {
            character.setAlive(true);
        }
        // Reset paused state
        this.paused = false;
        // Clear existing pipes and start fresh
        if (pipeManager != null) {
            pipeManager.clearPipes(); // Assuming this method exists, or you might need pipeManager.getPipes().clear()
        }
       // if(logic != null){
         //   logic.reset();
        //}
    
    }

    @Override
    public void draw(Graphics g){
        if(logic.getBackground() != null){
            g.drawImage(logic.getBackground(), 0, 0, getWidth(), getHeight(), null);
        }
        logic.drawCharacter(g);
        logic.drawPipes(g);

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score.getCurrentScore(), 20, 40);

    }

    @Override
    public void handleInput(KeyEvent e){
        if(e.getKeyCode() == KeyEvent.VK_SPACE&& !paused && character != null && character.isAlive()){
            logic.characterJump();
        }
    }

    public void update(){
        if (!paused) {
            if(character != null && character.isAlive()) {
                             // อัพเดตตำแหน่งตัวละคร
                             character.update();
                         }
            
                         // ขยับท่อ
                        pipeManager.movePipes();

            for (Pipe pipe : pipeManager.getPipes()) {
                if (!pipe.isPassed() && character.getX() > pipe.getX() + pipe.getWidth()) {
                        score.increment();
                        pipe.setPassed(true);
                    }
                }

                         // ตรวจชน
         Rectangle birdRect = character.getBounds();
         if (pipeManager.checkCollision(birdRect)) {
             character.setAlive(false); // GameOver
         }
        }
            

         if (pipeManager.getPipes().isEmpty() || pipeManager.getPipes().get(pipeManager.getPipes().size() - 1).getX() < getWidth() - 200) {
             pipeManager.spawnPipe();
         }
             // ถ้า character ตาย -> ไปหน้า GameOverScreen
             if (character != null && !character.isAlive()) {
                app.setScreen(new GameOverScreen(app, score.getCurrentScore(), score.getHighScore(),null, score.getPlayerName(), Player));
             }
        
        logic.update();
        
    }
    

    public boolean GameOver(){
        //return !character.isAlive();
        return character != null && !character.isAlive();
    }
}