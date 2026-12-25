package nro;

public final class ModMenu implements IActionListener {
   public static boolean lowLag = false;
   private static final ModMenu instance = new ModMenu();

   // Menu category IDs
   private static final int CAT_MAIN = 0;
   private static final int CAT_FARM = 100;
   private static final int CAT_AFK = 101;
   private static final int CAT_ZONE_BOSS = 102;
   private static final int CAT_UTIL = 103;

   // InputDlg confirm IDs
   private static final int INPUT_CHANGE_ZONE = 201;
   private static final int INPUT_AUTO_ZONE = 202;
   private static final int INPUT_AUTO_CHAT = 203;

   private ModMenu() {
   }

   public static void notify(String text) {
      if (GameScr.info1 != null) {
         GameScr.info1.a(text, 0);
      }
   }

   public static void openMenu() {
      ModAFK.loadConfigOnce();
      MyVector items = new MyVector("ModMenu");
      items.addElement(new CommandLine("1. Auto Farm & Nhặt", instance, CAT_FARM, null));
      items.addElement(new CommandLine("2. Treo máy & Sống sót", instance, CAT_AFK, null));
      items.addElement(new CommandLine("3. Boss & Đổi khu", instance, CAT_ZONE_BOSS, null));
      items.addElement(new CommandLine("4. Tiện ích & Giao diện", instance, CAT_UTIL, null));
      items.addElement(new CommandLine("Tắt hết Auto", instance, 14, null));
      main.GameCanvas.menu.startAt(items);
   }

   private static void openFarmMenu() {
      MyVector items = new MyVector("ModFarm");
      items.addElement(new CommandLine("Auto TS: " + onOff(AutoTs.isEnabled()), instance, 1, null));
      items.addElement(new CommandLine("Đánh tại chỗ (AK): " + onOff(AutoTs.autoAttackInPlace), instance, 2, null));
      items.addElement(new CommandLine("Auto Nhặt đồ: " + onOff(AutoTs.autoPick), instance, 15, null));

      Char me = Char.myCharz();
      if (me != null && me.aQ != null) {
         items.addElement(new CommandLine("Chỉ đánh: " + AutoTs.getMobNameById(me.aQ.C), instance, 20, null));
      } else {
         items.addElement(new CommandLine("Chỉ đánh quái đang chọn", instance, 20, null));
      }

      String filterLabel = AutoTs.targetMobTemplateId >= 0
         ? "Đánh tất cả (đang lọc: " + AutoTs.getMobNameById(AutoTs.targetMobTemplateId) + ")"
         : "Đánh tất cả quái";
      items.addElement(new CommandLine(filterLabel, instance, 21, null));
      items.addElement(new CommandLine("< Quay lại", instance, CAT_MAIN, null));
      main.GameCanvas.menu.startAt(items);
   }

   private static void openAfkMenu() {
      MyVector items = new MyVector("ModAfk");
      items.addElement(new CommandLine("Auto Login & Về khu: " + onOff(ModAFK.autoLogin), instance, 3, null));
      items.addElement(new CommandLine("Auto Đậu + Đệ + Bang: " + onOff(ModAFK.autoBeanPro), instance, 4, null));
      items.addElement(new CommandLine("Auto Về nhà khi chết: " + onOff(ModAFK.autoRevive), instance, 5, null));
      items.addElement(new CommandLine("Auto Skill Buff: " + onOff(ModAFK.autoBuff), instance, 6, null));
      items.addElement(new CommandLine("Auto Item 10p: " + onOff(ModAFK.autoItem), instance, 7, null));
      items.addElement(new CommandLine("Auto Hợp Thể: " + onOff(ModAFK.autoFusion), instance, 8, null));
      items.addElement(new CommandLine("Chống AFK: " + onOff(ModAFK.antiAfk), instance, 12, null));
      items.addElement(new CommandLine("< Quay lại", instance, CAT_MAIN, null));
      main.GameCanvas.menu.startAt(items);
   }

   private static void openZoneBossMenu() {
      MyVector items = new MyVector("ModZoneBoss");
      items.addElement(new CommandLine("Đổi khu nhanh...", instance, 22, null));
      items.addElement(new CommandLine("Auto vào khu...", instance, 23, null));
      if (ModAFK.autoZoneTarget >= 0) {
         items.addElement(new CommandLine("Hủy Auto vào khu " + ModAFK.autoZoneTarget, instance, 24, null));
      }
      items.addElement(new CommandLine("Bảng TB Boss: " + onOff(ModBoss.showBoss), instance, 9, null));
      items.addElement(new CommandLine("Dò Boss trong map: " + onOff(ModBoss.autoScanBoss), instance, 10, null));
      items.addElement(new CommandLine("< Quay lại", instance, CAT_MAIN, null));
      main.GameCanvas.menu.startAt(items);
   }

   private static void openUtilMenu() {
      MyVector items = new MyVector("ModUtil");
      items.addElement(new CommandLine("Xóa nền giảm lag: " + onOff(lowLag), instance, 11, null));
      items.addElement(new CommandLine("HUD Map & Đệ tử: " + onOff(ModAFK.showInfoHud), instance, 17, null));
      items.addElement(new CommandLine("Auto Chat (15s): " + onOff(ModAFK.autoChat), instance, 16, null));
      items.addElement(new CommandLine("Nhập nội dung Auto Chat...", instance, 25, null));
      items.addElement(new CommandLine("Hợp thể / Tách ngay", instance, 13, null));
      items.addElement(new CommandLine("< Quay lại", instance, CAT_MAIN, null));
      main.GameCanvas.menu.startAt(items);
   }

   private static String onOff(boolean v) {
      return v ? "BẬT" : "TẮT";
   }

   public void perform(int id, Object p) {
      switch (id) {
      case CAT_MAIN:
         openMenu();
         break;
      case CAT_FARM:
         openFarmMenu();
         break;
      case CAT_AFK:
         openAfkMenu();
         break;
      case CAT_ZONE_BOSS:
         openZoneBossMenu();
         break;
      case CAT_UTIL:
         openUtilMenu();
         break;

      // Farm submenu
      case 1:
         AutoTs.toggle();
         openFarmMenu();
         break;
      case 2:
         AutoTs.toggleAttackInPlace();
         openFarmMenu();
         break;
      case 15:
         AutoTs.autoPick = !AutoTs.autoPick;
         ModAFK.saveConfig();
         notify("Auto Nhặt đồ: " + onOff(AutoTs.autoPick));
         openFarmMenu();
         break;
      case 20:
         Char me = Char.myCharz();
         if (me != null && me.aQ != null) {
            AutoTs.targetMobTemplateId = me.aQ.C;
            notify("Auto TS: Chỉ đánh " + AutoTs.getMobNameById(me.aQ.C));
         } else {
            notify("Hãy chọn 1 con quái trên map trước!");
         }
         openFarmMenu();
         break;
      case 21:
         AutoTs.targetMobTemplateId = -1;
         notify("Auto TS: Đánh tất cả quái");
         openFarmMenu();
         break;

      // AFK submenu
      case 3:
         ModAFK.autoLogin = !ModAFK.autoLogin;
         ModAFK.saveConfig();
         notify("Auto Login & Về khu: " + onOff(ModAFK.autoLogin));
         openAfkMenu();
         break;
      case 4:
         ModAFK.autoBeanPro = !ModAFK.autoBeanPro;
         ModAFK.saveConfig();
         notify("Auto Đậu Pro: " + onOff(ModAFK.autoBeanPro));
         openAfkMenu();
         break;
      case 5:
         ModAFK.autoRevive = !ModAFK.autoRevive;
         ModAFK.saveConfig();
         notify("Auto Về nhà khi chết: " + onOff(ModAFK.autoRevive));
         openAfkMenu();
         break;
      case 6:
         ModAFK.autoBuff = !ModAFK.autoBuff;
         ModAFK.saveConfig();
         notify("Auto Skill Buff: " + onOff(ModAFK.autoBuff));
         openAfkMenu();
         break;
      case 7:
         ModAFK.autoItem = !ModAFK.autoItem;
         ModAFK.saveConfig();
         notify("Auto Item 10p: " + onOff(ModAFK.autoItem));
         openAfkMenu();
         break;
      case 8:
         ModAFK.autoFusion = !ModAFK.autoFusion;
         ModAFK.saveConfig();
         notify("Auto Hợp Thể: " + onOff(ModAFK.autoFusion));
         openAfkMenu();
         break;
      case 12:
         ModAFK.antiAfk = !ModAFK.antiAfk;
         ModAFK.saveConfig();
         notify("Chống AFK: " + onOff(ModAFK.antiAfk));
         openAfkMenu();
         break;

      // Zone & Boss submenu
      case 9:
         ModBoss.toggleShow();
         ModAFK.saveConfig();
         openZoneBossMenu();
         break;
      case 10:
         ModBoss.toggleScan();
         openZoneBossMenu();
         break;
      case 22:
         main.GameCanvas.getInputDlg().a("Nhập số khu cần chuyển:", new CommandLine(mResources.OK, instance, INPUT_CHANGE_ZONE, null), 1);
         break;
      case 23:
         main.GameCanvas.getInputDlg().a("Nhập số khu muốn Auto vào:", new CommandLine(mResources.OK, instance, INPUT_AUTO_ZONE, null), 1);
         break;
      case 24:
         ModAFK.stopAutoZone();
         notify("Đã hủy Auto vào khu");
         openZoneBossMenu();
         break;

      // Util submenu
      case 11:
         lowLag = !lowLag;
         ModAFK.saveConfig();
         notify("Xóa nền giảm lag: " + onOff(lowLag));
         openUtilMenu();
         break;
      case 17:
         ModAFK.showInfoHud = !ModAFK.showInfoHud;
         ModAFK.saveConfig();
         notify("HUD Map & Đệ tử: " + onOff(ModAFK.showInfoHud));
         openUtilMenu();
         break;
      case 16:
         if (!ModAFK.autoChat && (ModAFK.autoChatText == null || ModAFK.autoChatText.length() == 0)) {
            main.GameCanvas.getInputDlg().a("Nhập nội dung Auto Chat:", new CommandLine(mResources.OK, instance, INPUT_AUTO_CHAT, null), 0);
         } else {
            ModAFK.autoChat = !ModAFK.autoChat;
            notify("Auto Chat: " + onOff(ModAFK.autoChat));
            openUtilMenu();
         }
         break;
      case 25:
         main.GameCanvas.getInputDlg().a("Nhập nội dung Auto Chat:", new CommandLine(mResources.OK, instance, INPUT_AUTO_CHAT, null), 0);
         if (ModAFK.autoChatText != null && ModAFK.autoChatText.length() > 0) {
            main.GameCanvas.getInputDlg().a.setText(ModAFK.autoChatText);
         }
         break;
      case 13:
         if (!ModAFK.usePorata(Char.myCharz())) {
            notify("Không tìm thấy Bông tai Porata trong hành trang");
         }
         break;

      // Turn off all
      case 14:
         AutoTs.setEnabled(false);
         AutoTs.autoAttackInPlace = false;
         AutoTs.autoPick = false;
         ModAFK.autoLogin = false;
         ModAFK.autoBeanPro = false;
         ModAFK.autoRevive = false;
         ModAFK.autoBuff = false;
         ModAFK.autoItem = false;
         ModAFK.autoFusion = false;
         ModAFK.antiAfk = false;
         ModAFK.autoChat = false;
         ModAFK.stopAutoZone();
         ModBoss.autoScanBoss = false;
         ModAFK.saveConfig();
         notify("Đã tắt toàn bộ Auto");
         break;

      // InputDlg callbacks
      case INPUT_CHANGE_ZONE: {
         String val = main.GameCanvas.getInputDlg().a.getText().trim();
         main.GameCanvas.endDlg();
         try {
            int zone = Integer.parseInt(val);
            Service.gI().f(zone);
            notify("Đang chuyển sang khu " + zone);
         } catch (Exception e) {
            notify("Số khu không hợp lệ!");
         }
         break;
      }
      case INPUT_AUTO_ZONE: {
         String val = main.GameCanvas.getInputDlg().a.getText().trim();
         main.GameCanvas.endDlg();
         try {
            int zone = Integer.parseInt(val);
            ModAFK.toggleAutoZone(zone);
         } catch (Exception e) {
            notify("Số khu không hợp lệ!");
         }
         break;
      }
      case INPUT_AUTO_CHAT: {
         String val = main.GameCanvas.getInputDlg().a.getText().trim();
         main.GameCanvas.endDlg();
         if (val.length() > 0) {
            ModAFK.autoChatText = val;
            ModAFK.autoChat = true;
            ModAFK.saveConfig();
            notify("Auto Chat: BẬT (" + val + ")");
         } else {
            ModAFK.autoChat = false;
            notify("Auto Chat: TẮT");
         }
         break;
      }
      }
   }

   public static boolean handleChat(String raw) {
      if (raw == null) {
         return false;
      }
      String cmd = raw.trim();
      String lower = cmd.toLowerCase();

      if (lower.equals("mod") || lower.equals("/mod") || lower.equals("menu")) {
         openMenu();
         return true;
      }
      if (lower.equals("ts") || lower.equals("/ts")) {
         AutoTs.toggle();
         return true;
      }
      if (lower.equals("ts on")) {
         AutoTs.setEnabled(true);
         return true;
      }
      if (lower.equals("ts off")) {
         AutoTs.setEnabled(false);
         return true;
      }
      if (lower.startsWith("ts mob ")) {
         String arg = lower.substring(7).trim();
         if (arg.equals("all") || arg.equals("-1")) {
            AutoTs.targetMobTemplateId = -1;
            notify("Auto TS: Đánh tất cả quái");
         } else {
            try {
               AutoTs.targetMobTemplateId = Integer.parseInt(arg);
               notify("Auto TS: Chỉ đánh " + AutoTs.getMobNameById(AutoTs.targetMobTemplateId));
            } catch (Exception e) {
               notify("Sai cú pháp! Dùng: ts mob <id> hoặc ts mob all");
            }
         }
         return true;
      }
      if (lower.equals("ak") || lower.equals("/ak")) {
         AutoTs.toggleAttackInPlace();
         return true;
      }
      if (lower.equals("nhat") || lower.equals("/nhat")) {
         AutoTs.autoPick = !AutoTs.autoPick;
         ModAFK.saveConfig();
         notify("Auto Nhặt đồ: " + onOff(AutoTs.autoPick));
         return true;
      }
      if (lower.equals("autologin") || lower.equals("/autologin") || lower.equals("al") || lower.equals("/al")) {
         ModAFK.autoLogin = !ModAFK.autoLogin;
         ModAFK.saveConfig();
         notify("Auto Login & Về khu: " + onOff(ModAFK.autoLogin));
         return true;
      }
      if (lower.equals("dau") || lower.equals("/dau")) {
         ModAFK.autoBeanPro = !ModAFK.autoBeanPro;
         ModAFK.saveConfig();
         notify("Auto Đậu Pro: " + onOff(ModAFK.autoBeanPro));
         return true;
      }
      if (lower.equals("hs") || lower.equals("/hs")) {
         ModAFK.autoRevive = !ModAFK.autoRevive;
         ModAFK.saveConfig();
         notify("Auto Về nhà khi chết: " + onOff(ModAFK.autoRevive));
         return true;
      }
      if (lower.equals("buff") || lower.equals("/buff")) {
         ModAFK.autoBuff = !ModAFK.autoBuff;
         ModAFK.saveConfig();
         notify("Auto Skill Buff: " + onOff(ModAFK.autoBuff));
         return true;
      }
      if (lower.equals("item") || lower.equals("/item")) {
         ModAFK.autoItem = !ModAFK.autoItem;
         ModAFK.saveConfig();
         notify("Auto Item 10p: " + onOff(ModAFK.autoItem));
         return true;
      }
      if (lower.equals("ht") || lower.equals("/ht")) {
         ModAFK.autoFusion = !ModAFK.autoFusion;
         ModAFK.saveConfig();
         notify("Auto Hợp Thể: " + onOff(ModAFK.autoFusion));
         return true;
      }
      if (lower.equals("ht now")) {
         if (!ModAFK.usePorata(Char.myCharz())) {
            notify("Không tìm thấy Bông tai Porata trong hành trang");
         }
         return true;
      }
      if (lower.equals("info") || lower.equals("/info") || lower.equals("pet") || lower.equals("/pet")) {
         ModAFK.showInfoHud = !ModAFK.showInfoHud;
         ModAFK.saveConfig();
         notify("HUD Map & Đệ tử: " + onOff(ModAFK.showInfoHud));
         return true;
      }
      if (lower.equals("chat off") || lower.equals("/chat off")) {
         ModAFK.autoChat = false;
         notify("Auto Chat: TẮT");
         return true;
      }
      if (lower.startsWith("chat ") && cmd.length() > 5) {
         ModAFK.autoChatText = cmd.substring(5).trim();
         ModAFK.autoChat = true;
         ModAFK.saveConfig();
         notify("Auto Chat: BẬT (" + ModAFK.autoChatText + ")");
         return true;
      }
      if (lower.equals("boss") || lower.equals("/boss")) {
         ModBoss.toggleShow();
         ModAFK.saveConfig();
         return true;
      }
      if (lower.equals("doboss") || lower.equals("/doboss")) {
         ModBoss.toggleScan();
         return true;
      }
      if (lower.equals("xbg") || lower.equals("/xbg")) {
         lowLag = !lowLag;
         ModAFK.saveConfig();
         notify("Xóa nền giảm lag: " + onOff(lowLag));
         return true;
      }
      if (lower.equals("afk") || lower.equals("/afk")) {
         ModAFK.antiAfk = !ModAFK.antiAfk;
         ModAFK.saveConfig();
         notify("Chống AFK: " + onOff(ModAFK.antiAfk));
         return true;
      }
      if (lower.startsWith("akhu ") || lower.startsWith("autokhu ")) {
         String arg = lower.startsWith("akhu ") ? lower.substring(5).trim() : lower.substring(8).trim();
         if (arg.equals("off") || arg.equals("huy")) {
            ModAFK.stopAutoZone();
            notify("Đã hủy Auto vào khu");
         } else {
            try {
               ModAFK.toggleAutoZone(Integer.parseInt(arg));
            } catch (Exception e) {
               notify("Sai cú pháp! Dùng: akhu <số khu> hoặc akhu off");
            }
         }
         return true;
      }
      if (lower.startsWith("k ")) {
         try {
            int zone = Integer.parseInt(lower.substring(2).trim());
            Service.gI().f(zone);
            notify("Đang chuyển sang khu " + zone);
         } catch (Exception e) {
            notify("Sai cú pháp! Dùng: k <số khu>");
         }
         return true;
      }
      if (lower.equals("help") || lower.equals("/help")) {
         notify("Lệnh: mod, ts, ak, nhat, al, dau, hs, buff, item, ht, info, chat <nd>, boss, doboss, k <khu>, akhu <khu>, xbg, afk");
         return true;
      }

      return false;
   }

   public static void updateInGame() {
      AutoTs.update();
      ModAFK.updateInGame();
      ModBoss.update();
   }

   public static void paint(mGraphics g) {
      AutoTs.paint(g);
      ModAFK.paintInfoHud(g);
      ModBoss.paint(g);
   }
}
