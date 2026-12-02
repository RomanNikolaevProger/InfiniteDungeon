import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameProcessor {
    int StageID = 0;
    List<LetterOnDisplay> text = new ArrayList<>();
    int Difficulty = 0;
    int GameMode = 0;
    int Class = 0;
    boolean PressedA;
    boolean PressedD;
    boolean PressedS;
    boolean PressedW;
    boolean PressedC;
    boolean PressedE;
    boolean PressedX;
    boolean PressedEPreviousTick;
    boolean PressedCPreviousTick;
    boolean SoulTraderMenuOpened;
    boolean AlchemistMenuOpened;
    boolean LittleVampireMenuOpened;
    boolean BlacksmithMenuOpened;
    boolean CampfireMenuOpened;
    boolean PandoraBoxMenuOpened;
    boolean ManekiNekoMenuOpened;
    boolean SomethingMenuOpened;
    boolean PortalMenuOpened;
    boolean CultistMenuOpened;
    int CultistRootProgress;
    int RoomX;
    int RoomY;
    int[][] Dungeon = new int[5][5];
    boolean[][] DungeonInteraction = new boolean[5][5];
    double PlayerX = 980;
    double PlayerY = 540;
    double PlayerSpeedX = 0;
    double PlayerSpeedY = 0;
    double Inertion = 0.5;
    double DashInertion = 0.65;
    double Speed = 10;  // (MaxSpeed+Speed)*Inertion=MaxSpeed => MaxSpeed = Speed*Inertion/(1-Inertion), Speed = MaxSpeed*(1-Inertion)/Inertion
    int[][] Tiles = new int[29][17];

    RoomReader Rooms = new RoomReader();

    public int[][] getTiles() {
        return(Tiles);
    }
    public void SetTiles() {
        try {
            System.arraycopy(Rooms.ReadRoom(Dungeon[RoomY][RoomX]), 0, Tiles, 0, 17);
            if (DungeonInteraction[RoomY][RoomX] && Dungeon[RoomY][RoomX] < 45 && Dungeon[RoomY][RoomX] > 29) {
                Tiles[8][14] = 13;
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        if (Dungeon[RoomY][RoomX]<15) {
            Tiles[5][12] = 14;
            Tiles[4][12] = 15;
            Tiles[5][11] = 16;
            Tiles[4][11] = 17;
            Tiles[5][16] = 18;
            Tiles[4][16] = 19;
        }
    }

    public void GenerateDungeon() {
        DungeonGenerator DG = new DungeonGenerator();
        DungeonInteraction = new boolean[5][5];
        Dungeon = DG.CreateDungeon(5,5);
        RoomX = 5/2;
        RoomY = 5/2;
        PlayerX = 980;
        PlayerY = 540;
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                System.out.print(Dungeon[i][j]+" ");
            }
            System.out.println();
        }
    }

    public void AddText(String txt, int X, int Y) {
        int LetterX = 0;
        for (int i = 0; i < txt.length(); i++) {
            if (txt.charAt(i) != ' ') {
                text.add(new LetterOnDisplay(Character.toString(txt.charAt(i)), X + LetterX, Y));
            }
            if (txt.charAt(i) == '.' || txt.charAt(i) == '!' || Character.toString(txt.charAt(i)).equals("'")) {
                LetterX += 10;
            } else {
                LetterX+=35;
            }
        }
    }


    public void tick() {
        if (StageID==-1) {
            if (PlayerX+PlayerSpeedX > 1824) {
                PlayerX = 32;
                RoomX++;
                System.out.println(RoomX+" "+RoomY);
                SetTiles();
            }
            if (PlayerX+PlayerSpeedX < 32) {
                PlayerX = 1824;
                RoomX--;
                System.out.println(RoomX+" "+RoomY);
                SetTiles();
            }
            if (PlayerY+PlayerSpeedY > 1056) {
                PlayerY = 32;
                RoomY ++;
                System.out.println(RoomX+" "+RoomY);
                SetTiles();
            }
            if (PlayerY+PlayerSpeedY < 32) {
                PlayerY = 1056;
                RoomY --;
                System.out.println(RoomX+" "+RoomY);
                SetTiles();
            }

            if (text.isEmpty()) {
                if (PressedA) {
                    PlayerSpeedX -= Speed;
                    if (PressedC && !(PressedCPreviousTick)) {
                        PlayerSpeedX = -90;
                    }
                }
                if (PressedD) {
                    PlayerSpeedX += Speed;
                    if (PressedC && !(PressedCPreviousTick)) {
                        PlayerSpeedX = 90;
                    }
                }
                if (PressedS) {
                    PlayerSpeedY += Speed;
                    if (PressedC && !(PressedCPreviousTick)) {
                        PlayerSpeedY = 90;
                    }
                }
                if (PressedW) {
                    PlayerSpeedY -= Speed;
                    if (PressedC && !(PressedCPreviousTick)) {
                        PlayerSpeedY = -90;
                    }
                }
            }
            if (Math.abs(PlayerSpeedX) < 1) {
                PlayerSpeedX = 0;
            } else {
                if (Math.abs(PlayerSpeedX) > 60) {
                    PlayerSpeedX *= DashInertion;
                } else {
                    PlayerSpeedX *=Inertion;
                }
            }
            if (Math.abs(PlayerSpeedY) < 1) {
                PlayerSpeedY = 0;
            } else {
                if (Math.abs(PlayerSpeedY) > 60) {
                    PlayerSpeedY *= DashInertion;
                } else {
                    PlayerSpeedY *=Inertion;
                }
            }
            if (PressedX && !(text.isEmpty())) {
                SoulTraderMenuOpened = false;
                AlchemistMenuOpened = false;
                LittleVampireMenuOpened = false;
                BlacksmithMenuOpened = false;
                CampfireMenuOpened = false;
                PandoraBoxMenuOpened = false;
                ManekiNekoMenuOpened = false;
                SomethingMenuOpened = false;
                PortalMenuOpened = false;
                CultistMenuOpened = false;
                text.clear();
            }
            if (PressedE && !(PressedEPreviousTick)) {
                int PlayerTileY = Math.min(Math.max((int)Math.round(PlayerY)/64,0),16);
                int PlayerTileX = Math.min(Math.max((int)Math.round(PlayerX)/64,0),28);

                if (text.isEmpty()) {
                    if (Tiles[PlayerTileY][PlayerTileX-1] == 14 || Tiles[PlayerTileY][PlayerTileX+1] == 14 || Tiles[PlayerTileY-1][PlayerTileX] == 14 || Tiles[PlayerTileY+1][PlayerTileX] == 14) {
                        SoulTraderMenuOpened = true;
                        AddText("welcome to soultrader's shop",45,100);
                        AddText("buy everything you need",45,150);
                    }
                    if (Tiles[PlayerTileY][PlayerTileX-1] == 16 || Tiles[PlayerTileY][PlayerTileX+1] == 16 || Tiles[PlayerTileY-1][PlayerTileX] == 16 || Tiles[PlayerTileY+1][PlayerTileX] == 16) {
                        AlchemistMenuOpened = true;
                        AddText("alchemist offers you to try new potion",45,100);
                        AddText("you will get a buff and a temporary debuff",45,150);
                    }
                    if (Tiles[PlayerTileY][PlayerTileX-1] == 18 || Tiles[PlayerTileY][PlayerTileX+1] == 18 || Tiles[PlayerTileY-1][PlayerTileX] == 18 || Tiles[PlayerTileY+1][PlayerTileX] == 18) {
                        LittleVampireMenuOpened = true;
                        AddText("the little vampire wants to eat",45,100);
                        AddText("you will get a buff but lose some hp",45,150);
                    }
                    if (Tiles[PlayerTileY][PlayerTileX-1] == 20 || Tiles[PlayerTileY][PlayerTileX+1] == 20 || Tiles[PlayerTileY-1][PlayerTileX] == 20 || Tiles[PlayerTileY+1][PlayerTileX] == 20) {
                        BlacksmithMenuOpened = true;
                        AddText("the blacksmith can upgrade your items",45,100);
                        AddText("choose what do you want to upgrade",45,150);
                    }
                    if (Tiles[PlayerTileY][PlayerTileX-1] == 22 || Tiles[PlayerTileY][PlayerTileX+1] == 22 || Tiles[PlayerTileY-1][PlayerTileX] == 22 || Tiles[PlayerTileY+1][PlayerTileX] == 22) {
                        CampfireMenuOpened = true;
                        Random rnd = new Random();
                        if (rnd.nextInt(20) < 19) {
                            AddText("sit and rest by the campfire", 45, 100);
                        } else {
                            AddText("you're filled with determination", 45, 100);
                        }
                        AddText("choose one permanent upgrade",45,150);
                    }
                    if (Tiles[PlayerTileY][PlayerTileX-1] == 23 || Tiles[PlayerTileY][PlayerTileX+1] == 23 || Tiles[PlayerTileY-1][PlayerTileX] == 23 || Tiles[PlayerTileY+1][PlayerTileX] == 23) {
                        PandoraBoxMenuOpened = true;
                        AddText("it is pandora's box", 45, 100);
                        AddText("do you want to open it? make your choice wisely...",45,150);
                    }
                    if (Tiles[PlayerTileY][PlayerTileX-1] == 24 || Tiles[PlayerTileY][PlayerTileX+1] == 24 || Tiles[PlayerTileY-1][PlayerTileX] == 24 || Tiles[PlayerTileY+1][PlayerTileX] == 24) {
                        ManekiNekoMenuOpened = true;
                        AddText("the maneki-neko wants to give you a gift", 45, 100);
                        AddText("you will get random gift",45,150);
                    }

                    if (Tiles[PlayerTileY][PlayerTileX-1] == 25 || Tiles[PlayerTileY][PlayerTileX+1] == 25 || Tiles[PlayerTileY-1][PlayerTileX] == 25 || Tiles[PlayerTileY+1][PlayerTileX] == 25) {
                        CultistMenuOpened = true;
                        AddText("the cultist wants to perform ritual...", 45, 100);
                        if (CultistRootProgress == 0) {
                            AddText("do you want give money to the cultist?", 45, 150);
                        }
                        if (CultistRootProgress == 1) {
                            AddText("do you want to give that item to cultist?", 45, 150);
                        }
                        if (CultistRootProgress == 2) {
                            AddText("do you want to get random debuff?", 45, 150);
                        }
                        if (CultistRootProgress == 3) {
                            AddText("the angel asks for blood. do you want give it?", 45, 150);
                        }
                    }
                    if (Tiles[PlayerTileY][PlayerTileX-1] == 11 || Tiles[PlayerTileY][PlayerTileX+1] == 11 || Tiles[PlayerTileY-1][PlayerTileX] == 11 || Tiles[PlayerTileY+1][PlayerTileX] == 11) {
                        PortalMenuOpened = true;
                        AddText("it is portal to next level", 45, 100);
                        AddText("do you want to leave that level and go to the next?", 45, 150);

                    }
                }

                if (Tiles[PlayerTileY][PlayerTileX-1] == 12 || Tiles[PlayerTileY][PlayerTileX+1] == 12 || Tiles[PlayerTileY-1][PlayerTileX] == 12 || Tiles[PlayerTileY+1][PlayerTileX] == 12) {
                    Tiles[8][14] = 13;
                    DungeonInteraction[RoomY][RoomX] = true;
                }
            }
            PressedCPreviousTick = PressedC;
            PressedEPreviousTick = PressedE;
            if (Tiles[Math.min(Math.max((int)Math.round(PlayerY+12)/64,0),16)][Math.min(Math.max((int)Math.round(PlayerX+PlayerSpeedX+18)/64,0),28)]!=2 || Tiles[Math.min(Math.max((int)Math.round(PlayerY-12)/64,0),16)][Math.min(Math.max((int)Math.round(PlayerX+PlayerSpeedX+18)/64,0),28)]!=2 || Tiles[Math.min(Math.max((int)Math.round(PlayerY+12)/64,0),16)][Math.min(Math.max((int)Math.round(PlayerX+PlayerSpeedX-18)/64,0),28)]!=2 || Tiles[Math.min(Math.max((int)Math.round(PlayerY-12)/64,0),16)][Math.min(Math.max((int)Math.round(PlayerX+PlayerSpeedX-18)/64,0),28)]!=2) {
                PlayerSpeedX=0;
            }
            if (Tiles[Math.min(Math.max((int)Math.round(PlayerY+12+PlayerSpeedY)/64,0),16)][Math.min(Math.max((int)Math.round(PlayerX+18)/64,0),28)]!=2 || Tiles[Math.min(Math.max((int)Math.round(PlayerY-12+PlayerSpeedY)/64,0),16)][Math.min(Math.max((int)Math.round(PlayerX+18)/64,0),28)]!=2 || Tiles[Math.min(Math.max((int)Math.round(PlayerY+12+PlayerSpeedY)/64,0),16)][Math.min(Math.max((int)Math.round(PlayerX-18)/64,0),28)]!=2 || Tiles[Math.min(Math.max((int)Math.round(PlayerY-12+PlayerSpeedY)/64,0),16)][Math.min(Math.max((int)Math.round(PlayerX-18)/64,0),28)]!=2) {
                PlayerSpeedY=0;
            }
            PlayerX+=PlayerSpeedX;
            PlayerY+=PlayerSpeedY;
        }
    }
}
