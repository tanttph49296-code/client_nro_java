package nro;

public final class ModMenu implements IActionListener {
   public static boolean lowLag = false;
   private static final ModMenu instance = new ModMenu();

   private ModMenu() {
   }

   public static void notify(String text) {
      if (GameScr.info1 != null) {
         GameScr.info1.a(text, 0);
      }
   }

   public static void openMenu() {
      MyVector items = new MyVector("ModMenu");
      items.addElement(new CommandLine("Auto TS: " + onOff(AutoTs.isEnabled()), instance, 1, null));
      items.addElement(new CommandLine("Auto Đánh tại chỗ (AK): " + onOff(AutoTs.autoAttackInPlace), instance, 2, null));
      items.addElement(new CommandLine("Auto Login & Về khu: " + onOff(ModAFK.autoLogin), instance, 3, null));
      items.addElement(new CommandLine("Auto Đậu + Đệ + Bang: " + onOff(ModAFK.autoBeanPro), instance, 4, null));
      items.addElement(new CommandLine("Auto Về nhà khi chết: " + onOff(ModAFK.autoRevive), instance, 5, null));
      items.addElement(new CommandLine("Auto Skill Buff: " + onOff(ModAFK.autoBuff), instance, 6, null));
      items.addElement(new CommandLine("Auto Dùng Item 10p: " + onOff(ModAFK.autoItem), instance, 7, null));
      items.addElement(new CommandLine("Auto Hợp Thể: " + onOff(ModAFK.autoFusion), instance, 8, null));
      items.addElement(new CommandLine("Hiện TB Boss: " + onOff(ModBoss.showBoss), instance, 9, null));
      items.addElement(new CommandLine("Dò Boss trong map: " + onOff(ModBoss.autoScanBoss), instance, 10, null));
      items.addElement(new CommandLine("Giảm lag (Xóa nền): " + onOff(lowLag), instance, 11, null));
      items.addElement(new CommandLine("Chống AFK: " + onOff(ModAFK.antiAfk), instance, 12, null));
      items.addElement(new CommandLine("Hợp thể / Tách ngay", instance, 13, null));
      items.addElement(new CommandLine("Tắt hết Auto", instance, 14, null));
      main.GameCanvas.menu.startAt(items);
   }

   private static String onOff(boolean v) {
      return v ? "BẬT" : "TẮT";
   }

   public void perform(int id, Object p) {
      switch (id) {
      case 1:
         AutoTs.toggle();
         break;
      case 2:
         AutoTs.toggleAttackInPlace();
         break;
      case 3:
         ModAFK.autoLogin = !ModAFK.autoLogin;
         notify("Auto Login & Về khu: " + onOff(ModAFK.autoLogin));
         break;
      case 4:
         ModAFK.autoBeanPro = !ModAFK.autoBeanPro;
         notify("Auto Đậu Pro: " + onOff(ModAFK.autoBeanPro));
         break;
      case 5:
         ModAFK.autoRevive = !ModAFK.autoRevive;
         notify("Auto Về nhà khi chết: " + onOff(ModAFK.autoRevive));
         break;
      case 6:
         ModAFK.autoBuff = !ModAFK.autoBuff;
         notify("Auto Skill Buff: " + onOff(ModAFK.autoBuff));
         break;
      case 7:
         ModAFK.autoItem = !ModAFK.autoItem;
         notify("Auto Dùng Item 10p: " + onOff(ModAFK.autoItem));
         break;
      case 8:
         ModAFK.autoFusion = !ModAFK.autoFusion;
         notify("Auto Hợp Thể: " + onOff(ModAFK.autoFusion));
         break;
      case 9:
         ModBoss.toggleShow();
         break;
      case 10:
         ModBoss.toggleScan();
         break;
      case 11:
         lowLag = !lowLag;
         notify("Giảm lag (Xóa nền): " + onOff(lowLag));
         break;
      case 12:
         ModAFK.antiAfk = !ModAFK.antiAfk;
         notify("Chống AFK: " + onOff(ModAFK.antiAfk));
         break;
      case 13:
         if (!ModAFK.usePorata(Char.myCharz())) {
            notify("Không tìm thấy Bông tai Porata trong hành trang");
         }
         break;
      case 14:
         AutoTs.setEnabled(false);
         AutoTs.autoAttackInPlace = false;
         ModAFK.autoLogin = false;
         ModAFK.autoBeanPro = false;
         ModAFK.autoRevive = false;
         ModAFK.autoBuff = false;
         ModAFK.autoItem = false;
         ModAFK.autoFusion = false;
         ModAFK.antiAfk = false;
         ModBoss.autoScanBoss = false;
         notify("Đã tắt toàn bộ Auto");
         break;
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
               notify("Auto TS: Chỉ đánh quái ID " + AutoTs.targetMobTemplateId);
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
      if (lower.equals("autologin") || lower.equals("/autologin")) {
         ModAFK.autoLogin = !ModAFK.autoLogin;
         notify("Auto Login & Về khu: " + onOff(ModAFK.autoLogin));
         return true;
      }
      if (lower.equals("dau") || lower.equals("/dau")) {
         ModAFK.autoBeanPro = !ModAFK.autoBeanPro;
         notify("Auto Đậu Pro: " + onOff(ModAFK.autoBeanPro));
         return true;
      }
      if (lower.equals("hs") || lower.equals("/hs")) {
         ModAFK.autoRevive = !ModAFK.autoRevive;
         notify("Auto Về nhà khi chết: " + onOff(ModAFK.autoRevive));
         return true;
      }
      if (lower.equals("buff") || lower.equals("/buff")) {
         ModAFK.autoBuff = !ModAFK.autoBuff;
         notify("Auto Skill Buff: " + onOff(ModAFK.autoBuff));
         return true;
      }
      if (lower.equals("item") || lower.equals("/item")) {
         ModAFK.autoItem = !ModAFK.autoItem;
         notify("Auto Dùng Item 10p: " + onOff(ModAFK.autoItem));
         return true;
      }
      if (lower.equals("ht") || lower.equals("/ht")) {
         ModAFK.autoFusion = !ModAFK.autoFusion;
         notify("Auto Hợp Thể: " + onOff(ModAFK.autoFusion));
         return true;
      }
      if (lower.equals("ht now")) {
         if (!ModAFK.usePorata(Char.myCharz())) {
            notify("Không tìm thấy Bông tai Porata trong hành trang");
         }
         return true;
      }
      if (lower.equals("boss") || lower.equals("/boss")) {
         ModBoss.toggleShow();
         return true;
      }
      if (lower.equals("doboss") || lower.equals("/doboss")) {
         ModBoss.toggleScan();
         return true;
      }
      if (lower.equals("xbg") || lower.equals("/xbg")) {
         lowLag = !lowLag;
         notify("Giảm lag (Xóa nền): " + onOff(lowLag));
         return true;
      }
      if (lower.equals("afk") || lower.equals("/afk")) {
         ModAFK.antiAfk = !ModAFK.antiAfk;
         notify("Chống AFK: " + onOff(ModAFK.antiAfk));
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
         notify("Lệnh: mod, ts, ts mob <id>, ak, autologin, dau, hs, buff, item, ht, boss, doboss, k <khu>, xbg, afk");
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
      ModBoss.paint(g);
   }
}
