package nro;

public final class ModBoss {
   public static boolean showBoss = true;
   public static boolean autoScanBoss = false;

   private static final int MAX_BOSSES = 5;
   private static final String[] bossNames = new String[MAX_BOSSES];
   private static final String[] bossMaps = new String[MAX_BOSSES];
   private static final long[] bossTimes = new long[MAX_BOSSES];
   private static int bossCount = 0;

   private static int scanZone = 0;
   private static long nextScanTime = 0L;

   private ModBoss() {
   }

   public static void toggleShow() {
      showBoss = !showBoss;
      ModMenu.notify(showBoss ? "Hiện Boss: BẬT" : "Hiện Boss: TẮT");
   }

   public static void toggleScan() {
      autoScanBoss = !autoScanBoss;
      scanZone = TileMap.n;
      nextScanTime = 0L;
      ModMenu.notify(autoScanBoss ? "Dò Boss trong map: BẬT" : "Dò Boss trong map: TẮT");
   }

   public static void onServerMessage(String msg) {
      if (msg == null || msg.length() == 0) {
         return;
      }

      if (msg.startsWith("BOSS ")) {
         String body = msg.substring(5).trim();
         String name = body;
         String map = "";
         int idx = body.indexOf(" vừa xuất hiện tại ");
         if (idx > 0) {
            name = body.substring(0, idx).trim();
            map = body.substring(idx + 19).trim();
         } else {
            idx = body.indexOf(" tại ");
            if (idx > 0) {
               name = body.substring(0, idx).trim();
               map = body.substring(idx + 5).trim();
            }
         }

         if (map.endsWith(".")) {
            map = map.substring(0, map.length() - 1).trim();
         }

         addBoss(name, map);
      }
   }

   private static void addBoss(String name, String map) {
      for (int i = MAX_BOSSES - 1; i > 0; --i) {
         bossNames[i] = bossNames[i - 1];
         bossMaps[i] = bossMaps[i - 1];
         bossTimes[i] = bossTimes[i - 1];
      }

      bossNames[0] = name;
      bossMaps[0] = map;
      bossTimes[0] = System.currentTimeMillis();
      if (bossCount < MAX_BOSSES) {
         ++bossCount;
      }
   }

   public static void update() {
      if (!autoScanBoss) {
         return;
      }

      Char me = Char.myCharz();
      if (me == null || Char.isLoadingMap) {
         return;
      }

      Char found = findBossInMap();
      if (found != null) {
         autoScanBoss = false;
         me.aU = found;
         ModMenu.notify("Đã thấy Boss: " + found.cName + " (Khu " + TileMap.n + ")");
         return;
      }

      long now = System.currentTimeMillis();
      if (now >= nextScanTime) {
         scanZone = (scanZone + 1) % 15;
         if (scanZone == TileMap.n) {
            scanZone = (scanZone + 1) % 15;
         }
         Service.gI().f(scanZone);
         nextScanTime = now + 2600L;
      }
   }

   public static Char findBossInMap() {
      for (int i = 0; i < GameScr.vCharInMap.size(); ++i) {
         Object obj = GameScr.vCharInMap.elementAt(i);
         if (obj instanceof Char) {
            Char c = (Char) obj;
            if (c != null && c.cName != null && c.cTypePk == 5 && c.cHP > 0) {
               return c;
            }
         }
      }
      return null;
   }

   public static void paint(mGraphics g) {
      if (!showBoss || bossCount == 0 || main.GameCanvas.panel.isShow) {
         return;
      }

      long now = System.currentTimeMillis();
      int y = 20;
      int x = main.GameCanvas.z - 4;
      for (int i = 0; i < bossCount; ++i) {
         long sec = (now - bossTimes[i]) / 1000L;
         if (sec > 900L) {
            continue;
         }
         String ago = sec < 60L ? sec + "s" : (sec / 60L) + "p";
         String line = bossNames[i];
         if (bossMaps[i] != null && bossMaps[i].length() > 0) {
            line = line + " - " + bossMaps[i];
         }
         line = line + " (" + ago + ")";
         mFont.d.drawString(g, line, x, y, 1, mFont.tahoma_7b_dark);
         y += 11;
      }
   }
}
