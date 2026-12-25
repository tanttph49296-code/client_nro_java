package nro;

public final class ModAFK {
   public static boolean autoLogin = false;
   public static boolean autoBeanPro = false;
   public static boolean autoRevive = false;
   public static boolean autoBuff = false;
   public static boolean autoItem = false;
   public static boolean autoFusion = false;
   public static boolean antiAfk = false;
   public static boolean autoChat = false;
   public static String autoChatText = "";
   public static boolean showInfoHud = true;
   public static int autoZoneTarget = -1;
   public static int autoZoneMapId = -1;

   private static boolean configLoaded = false;
   private static int savedMapId = -1;
   private static int savedZoneId = -1;
   private static boolean needZoneRecall = false;

   private static long nextLoginAttempt = 0L;
   private static long nextZoneRecall = 0L;
   private static long nextAutoZoneTry = 0L;
   private static long nextBeanCheck = 0L;
   private static long nextHarvestCheck = 0L;
   private static long nextClanBeanCheck = 0L;
   private static long nextReviveCheck = 0L;
   private static long nextBuffCheck = 0L;
   private static long nextItemCheck = 0L;
   private static long nextFusionCheck = 0L;
   private static long nextAntiAfk = 0L;
   private static long nextAutoChat = 0L;
   private static boolean petHungry = false;
   private static int antiAfkDir = 1;

   private static final short[] BUFF_ITEM_IDS = new short[]{
      381, 1150, // Cuồng nộ
      382, 1151, // Bổ huyết
      383, 1152, // Bổ khí
      384, 1153, // Giáp xên
      385, 1154, // Ẩn danh
      379        // Máy dò capsule
   };

   private static final short[] PORATA_IDS = new short[]{921, 454};

   private ModAFK() {
   }

   public static boolean isAutoZoneActive(int zoneId) {
      return autoZoneTarget >= 0 && autoZoneTarget == zoneId && autoZoneMapId == TileMap.l;
   }

   public static void toggleAutoZone(int zoneId) {
      if (zoneId < 0) {
         return;
      }
      if (isAutoZoneActive(zoneId)) {
         stopAutoZone();
         ModMenu.notify("Đã hủy Auto vào khu " + zoneId);
         return;
      }
      if (TileMap.n == zoneId) {
         stopAutoZone();
         ModMenu.notify("Bạn đang ở khu " + zoneId + " rồi");
         return;
      }
      autoZoneTarget = zoneId;
      autoZoneMapId = TileMap.l;
      nextAutoZoneTry = 0L;
      ModMenu.notify("Auto vào khu " + zoneId + ": BẬT");
   }

   public static void stopAutoZone() {
      autoZoneTarget = -1;
      autoZoneMapId = -1;
   }

   public static void loadConfigOnce() {
      if (configLoaded) {
         return;
      }
      configLoaded = true;
      try {
         byte[] data = Rms.loadRMS("mod_cfg_v1");
         if (data != null && data.length >= 11) {
            autoLogin = data[0] == 1;
            autoBeanPro = data[1] == 1;
            autoRevive = data[2] == 1;
            autoBuff = data[3] == 1;
            autoItem = data[4] == 1;
            autoFusion = data[5] == 1;
            antiAfk = data[6] == 1;
            ModMenu.lowLag = data[7] == 1;
            ModBoss.showBoss = data[8] == 1;
            showInfoHud = data[9] == 1;
            AutoTs.autoPick = data[10] == 1;
         }
         String savedChat = Rms.loadRMSString("mod_chat_v1");
         if (savedChat != null && savedChat.length() > 0) {
            autoChatText = savedChat;
         }
      } catch (Exception e) {
      }
   }

   public static void saveConfig() {
      try {
         byte[] data = new byte[11];
         data[0] = (byte)(autoLogin ? 1 : 0);
         data[1] = (byte)(autoBeanPro ? 1 : 0);
         data[2] = (byte)(autoRevive ? 1 : 0);
         data[3] = (byte)(autoBuff ? 1 : 0);
         data[4] = (byte)(autoItem ? 1 : 0);
         data[5] = (byte)(autoFusion ? 1 : 0);
         data[6] = (byte)(antiAfk ? 1 : 0);
         data[7] = (byte)(ModMenu.lowLag ? 1 : 0);
         data[8] = (byte)(ModBoss.showBoss ? 1 : 0);
         data[9] = (byte)(showInfoHud ? 1 : 0);
         data[10] = (byte)(AutoTs.autoPick ? 1 : 0);
         Rms.saveRMS("mod_cfg_v1", data);
         if (autoChatText != null && autoChatText.length() > 0) {
            Rms.saveRMSString("mod_chat_v1", autoChatText);
         }
      } catch (Exception e) {
      }
   }

   public static void paintInfoHud(mGraphics g) {
      if (!showInfoHud || (main.GameCanvas.panel != null && main.GameCanvas.panel.isShow)) {
         return;
      }

      Char me = Char.myCharz();
      if (me == null) {
         return;
      }

      int y = 66;
      String mapName = TileMap.k != null && TileMap.k.length() > 0 ? TileMap.k : ("Map " + TileMap.l);
      int players = GameScr.vCharInMap != null ? GameScr.vCharInMap.size() + 1 : 1;
      String zoneLine = mapName + " [K" + TileMap.n + " | " + players + "ng]";
      if (autoZoneTarget >= 0 && autoZoneMapId == TileMap.l) {
         zoneLine = zoneLine + " -> Auto K" + autoZoneTarget;
      }
      mFont.s.drawString(g, zoneLine, 5, y, 0, mFont.o);

      if (me.havePet && Char.myPetz() != null) {
         Char pet = Char.myPetz();
         if (pet.cHPFull > 0 || pet.cPower > 0) {
            String petLine = "Đệ: " + mSystem.numberTostring(pet.cHP) + "/" + mSystem.numberTostring(pet.cHPFull)
               + " | TN:" + mSystem.numberTostring(pet.cTiemNang)
               + " | TL:" + pet.cStamina;
            mFont.s.drawString(g, petLine, 5, y + 11, 0, mFont.o);
         }
      }
   }

   public static void onServerMessage(String msg) {
      if (msg == null) {
         return;
      }
      String lower = msg.toLowerCase();
      if (lower.indexOf("con đói") >= 0 || lower.indexOf("đậu thần") >= 0 && lower.indexOf("sư phụ") >= 0) {
         petHungry = true;
      }
   }

   public static void onDisconnect() {
      if (savedMapId >= 0 && savedZoneId >= 0) {
         needZoneRecall = true;
      }
      nextLoginAttempt = System.currentTimeMillis() + 5000L;
   }

   public static void updateOutOfGame() {
      loadConfigOnce();
      if (!autoLogin) {
         return;
      }

      long now = System.currentTimeMillis();
      if (now < nextLoginAttempt) {
         return;
      }

      if (InfoDlg.b || main.GameCanvas.currentDialog != null) {
         main.GameCanvas.endDlg();
         nextLoginAttempt = now + 2000L;
         return;
      }

      String acc = Rms.loadRMSString("acc");
      String pass = Rms.loadRMSString("pass");
      if (acc == null || acc.length() == 0 || pass == null || pass.length() == 0) {
         return;
      }

      nextLoginAttempt = now + 10000L;
      if (main.GameCanvas.loginScr == null) {
         main.GameCanvas.loginScr = new LoginScr();
      }
      main.GameCanvas.loginScr.doLogin();
   }

   public static void updateInGame() {
      loadConfigOnce();
      Char me = Char.myCharz();
      if (me == null || Char.isLoadingMap) {
         return;
      }

      long now = System.currentTimeMillis();

      // Auto Change Zone (spam enter target zone until entered or map changed)
      if (autoZoneTarget >= 0) {
         if (TileMap.l != autoZoneMapId) {
            stopAutoZone();
         } else if (TileMap.n == autoZoneTarget) {
            int entered = autoZoneTarget;
            stopAutoZone();
            ModMenu.notify("Đã vào khu " + entered + "!");
         } else if (now >= nextAutoZoneTry && !InfoDlg.b) {
            Service.gI().f(autoZoneTarget);
            nextAutoZoneTry = now + 1800L;
         }
      }

      // Track current map & zone; recall zone after reconnect
      if (TileMap.l >= 0 && TileMap.n >= 0) {
         if (needZoneRecall && autoLogin) {
            if (TileMap.l == savedMapId && TileMap.n != savedZoneId && now >= nextZoneRecall) {
               Service.gI().f(savedZoneId);
               nextZoneRecall = now + 3500L;
            } else if (TileMap.l == savedMapId && TileMap.n == savedZoneId) {
               needZoneRecall = false;
               ModMenu.notify("Đã về lại khu " + savedZoneId);
            }
         } else {
            savedMapId = TileMap.l;
            savedZoneId = TileMap.n;
         }
      }

      // Auto Revive / Return Home when dead
      if (autoRevive && (me.statusMe == 14 || me.cHP <= 0)) {
         if (now >= nextReviveCheck) {
            Service.gI().j();
            nextReviveCheck = now + 4000L;
         }
         return;
      }

      if (InfoDlg.b || ChatTextField.gI().b || ChatPopup.currChatPopup != null || main.GameCanvas.menu.a) {
         return;
      }

      // Auto Bean Pro (self + pet + harvest tree + ask clan)
      if (autoBeanPro) {
         updateBeanPro(me, now);
      }

      // Auto Buff Skills (do not interrupt active Tái tạo năng lượng charge)
      if (autoBuff && !me.bl && now >= nextBuffCheck) {
         updateBuffSkills(me, now);
         nextBuffCheck = now + 1500L;
      }

      // Auto Item (10m buffs)
      if (autoItem && now >= nextItemCheck) {
         updateAutoItems(me);
         nextItemCheck = now + 15000L;
      }

      // Auto Fusion (Porata)
      if (autoFusion && !me.isNhapThe && !me.bl && now >= nextFusionCheck) {
         if (usePorata(me)) {
            nextFusionCheck = now + 10000L;
         } else {
            nextFusionCheck = now + 5000L;
         }
      }

      // Auto Chat (every 15s)
      if (autoChat && autoChatText != null && autoChatText.length() > 0 && now >= nextAutoChat) {
         Service.gI().b(autoChatText);
         nextAutoChat = now + 15000L;
      }

      // Anti-AFK micro move (never interrupt Tái tạo năng lượng)
      if (antiAfk && !me.bl && now >= nextAntiAfk) {
         if (!AutoTs.isEnabled() && me.bP == null && me.statusMe == 1) {
            me.cx += antiAfkDir * 4;
            antiAfkDir = -antiAfkDir;
            Service.gI().g();
         }
         nextAntiAfk = now + 45000L;
      }
   }

   private static void updateBeanPro(Char me, long now) {
      if (now >= nextBeanCheck) {
         boolean selfNeed = (me.cHPFull > 0 && me.cHP <= me.cHPFull / 4)
            || (me.cMPFull > 0 && me.cMP <= me.cMPFull / 4);
         boolean petNeed = petHungry;
         if (!petNeed && Char.myPetz() != null && me.havePet) {
            Char pet = Char.myPetz();
            if ((pet.cHPFull > 0 && pet.cHP > 0 && pet.cHP <= pet.cHPFull / 4)
               || (pet.cMPFull > 0 && pet.cMP <= pet.cMPFull / 4)
               || (pet.cStamina > 0 && pet.cStamina < 100)) {
               petNeed = true;
            }
         }

         if (selfNeed || petNeed) {
            if (me.M()) {
               petHungry = false;
               nextBeanCheck = now + 8000L;
            } else {
               nextBeanCheck = now + 2000L;
            }
         } else {
            nextBeanCheck = now + 1200L;
         }
      }

      // Auto harvest magic tree when at home map (21=TD, 22=NM, 23=XD)
      if (now >= nextHarvestCheck && (TileMap.l == 21 || TileMap.l == 22 || TileMap.l == 23)) {
         if (GameScr.hpPotion < 10) {
            Service.gI().e((byte) 1);
         }
         nextHarvestCheck = now + 30000L;
      }

      // Auto ask clan for beans every 5 minutes if in a clan and beans < 10
      if (now >= nextClanBeanCheck && me.clan != null && GameScr.hpPotion < 10) {
         Service.gI().a(1, "", -1);
         nextClanBeanCheck = now + 305000L;
      }
   }

   private static void updateBuffSkills(Char me, long now) {
      if (me.bl) {
         return;
      }
      Skill[] bar = main.GameCanvas.isTouch ? GameScr.aP : GameScr.aO;
      if (bar == null) {
         return;
      }

      for (int i = 0; i < bar.length; ++i) {
         Skill sk = bar[i];
         if (sk == null || sk.template == null) {
            continue;
         }
         int id = sk.template.id;
         boolean wantCast = false;
         if (id == 8) {
            // Tái tạo năng lượng when HP or MP < 40%
            if ((me.cHPFull > 0 && me.cHP < me.cHPFull * 2 / 5)
               || (me.cMPFull > 0 && me.cMP < me.cMPFull * 2 / 5)) {
               wantCast = true;
            }
         } else if (id == 19 || id == 13 || id == 21) {
            // Khiên năng lượng (19), Biến khỉ (13), Huýt sáo (21)
            wantCast = true;
         }

         if (wantCast && AutoTs.isSkillReady(me, sk, now)) {
            GameScr.gI().autoTsUseSkill(sk);
            return;
         }
      }
   }

   private static void updateAutoItems(Char me) {
      if (me.arrItemBag == null) {
         return;
      }

      for (int i = 0; i < BUFF_ITEM_IDS.length; ++i) {
         short tplId = BUFF_ITEM_IDS[i];
         int idx = findBagItem(me, tplId);
         if (idx >= 0) {
            Item it = me.arrItemBag[idx];
            if (it != null && it.template != null && !ItemTime.a(it.template.f)) {
               Service.gI().a((byte) 0, (byte) 1, (byte) -1, tplId);
               return;
            }
         }
      }
   }

   public static boolean usePorata(Char me) {
      if (me == null || me.arrItemBag == null) {
         return false;
      }
      for (int i = 0; i < PORATA_IDS.length; ++i) {
         int idx = findBagItem(me, PORATA_IDS[i]);
         if (idx >= 0) {
            Service.gI().a((byte) 0, (byte) 1, (byte) -1, PORATA_IDS[i]);
            return true;
         }
      }
      return false;
   }

   private static int findBagItem(Char me, short templateId) {
      if (me == null || me.arrItemBag == null) {
         return -1;
      }
      for (int i = 0; i < me.arrItemBag.length; ++i) {
         Item it = me.arrItemBag[i];
         if (it != null && it.template != null && it.template.a == templateId) {
            return i;
         }
      }
      return -1;
   }
}
