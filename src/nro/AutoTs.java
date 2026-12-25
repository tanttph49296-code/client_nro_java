package nro;

public final class AutoTs {
   private static boolean enabled;
   public static boolean autoAttackInPlace = false;
   public static boolean autoPick = false;
   public static int targetMobTemplateId = -1;

   private static long nextSkill;
   private static long nextMove;
   private static long nextBean;
   private static long nextPick;
   private static long lastBean;
   private static Mob target;

   // Anti-stuck item pick tracking
   private static int lastPickItemId = -1;
   private static int pickFailCount = 0;
   private static int skipItemId = -1;
   private static long skipItemUntil = 0L;

   private static final int PICK_RANGE = 140;
   private static final int PICK_USE = 45;
   private static final int AK_RANGE = 160;
   private static final int STEP_DIST = 64;
   private static final long MOVE_DELAY_MS = 160L;

   private AutoTs() {
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static void toggle() {
      setEnabled(!enabled);
   }

   public static void setEnabled(boolean value) {
      enabled = value;
      if (enabled) {
         autoAttackInPlace = false;
      } else {
         target = null;
      }
      resetPickFail();

      if (GameScr.info1 != null) {
         GameScr.info1.a(enabled ? "Auto TS: BẬT" : "Auto TS: TẮT", 0);
      }
   }

   public static void toggleAttackInPlace() {
      autoAttackInPlace = !autoAttackInPlace;
      if (autoAttackInPlace) {
         enabled = false;
         target = null;
      }

      if (GameScr.info1 != null) {
         GameScr.info1.a(autoAttackInPlace ? "Auto đánh tại chỗ (AK): BẬT" : "Auto đánh tại chỗ (AK): TẮT", 0);
      }
   }

   private static void resetPickFail() {
      lastPickItemId = -1;
      pickFailCount = 0;
      skipItemId = -1;
      skipItemUntil = 0L;
   }

   public static boolean isSkillReady(Char me, Skill skill, long now) {
      if (skill == null || skill.template == null || skill.j) {
         return false;
      }

      if (skill.f > 0L && now - skill.f < (long)skill.e) {
         return false;
      }

      if (skill.template.d == 1) {
         if (me.cMP < me.cMPFull * skill.i / 100) {
            return false;
         }
      } else if (skill.template.d != 2 && me.cMP < skill.i) {
         return false;
      }

      return skill.template.maxPoint <= 0 || skill.point != 0;
   }

   public static String getMobNameById(int templateId) {
      if (Mob.arrMobTemplate != null && templateId >= 0 && templateId < Mob.arrMobTemplate.length) {
         MobTemplate t = Mob.arrMobTemplate[templateId];
         if (t != null && t.type != null && t.type.length() > 0) {
            return t.type;
         }
      }
      return "ID " + templateId;
   }

   public static void update() {
      if ((!enabled && !autoAttackInPlace && !autoPick) || paused()) {
         return;
      }

      Char me = Char.myCharz();
      long now = System.currentTimeMillis();

      // 1. Wait for Tái tạo năng lượng (me.bl) to finish or fill HP & MP
      if (me.bl) {
         boolean hpFull = me.cHPFull <= 0 || me.cHP >= me.cHPFull;
         boolean mpFull = me.cMPFull <= 0 || me.cMP >= me.cMPFull;
         if (hpFull && mpFull) {
            Service.gI().c((byte)3);
            me.bl = false;
         } else {
            return;
         }
      }

      // 2. Eat bean first if HP/MP critically low (when TS is on)
      if (enabled && now >= nextBean && needBean(me)) {
         if (me.M()) {
            lastBean = now;
            nextBean = now + 8000L;
         } else {
            nextBean = now + 1500L;
         }
         return;
      }

      // 3. Pick nearby owned/free items (anti-stuck)
      if ((enabled || autoPick) && now >= nextPick) {
         ItemMap item = nearestItem(me, now);
         if (item != null) {
            if (pickItem(me, item, now)) {
               nextPick = now + 300L;
            } else {
               nextPick = now + MOVE_DELAY_MS;
            }
            if (enabled) {
               return;
            }
         } else {
            nextPick = now + 250L;
         }
      }

      // 4. Attack in place (AK) mode
      if (autoAttackInPlace && !enabled) {
         updateAttackInPlace(me, now);
         return;
      }

      if (!enabled) {
         return;
      }

      // 5. Select or refresh alive target mob
      if (target == null || !isValidTarget(target)) {
         target = nearestMob(me);
         nextSkill = 0L;
      }

      // 6. If all mobs are dead, pre-position to nearest mob spawn point (xFirst, yFirst)
      if (target == null) {
         if (now >= nextMove) {
            Mob respawnMob = nearestRespawnMob(me);
            if (respawnMob != null) {
               int rx = respawnMob.xFirst > 0 ? respawnMob.xFirst : respawnMob.x;
               int ry = respawnMob.yFirst > 0 ? respawnMob.yFirst : respawnMob.y;
               if (Math.abs(me.cx - rx) > 48 || Math.abs(me.cy - ry) > 48) {
                  moveStepToward(me, rx, ry, now);
               }
            }
         }
         return;
      }

      // 7. Pick ready attack skill and compute true attack range from Skill.g / Skill.h
      Skill skill = selectSkill(me, now);
      int rangeX = 65;
      int rangeY = 55;
      if (skill != null) {
         if (skill.g > 0) {
            rangeX = Math.max(42, Math.min(skill.g - 15, 160));
         }
         if (skill.h > 0) {
            rangeY = Math.max(40, Math.min(skill.h - 10, 110));
         }
      } else if (me.myskill != null) {
         if (me.myskill.g > 0) {
            rangeX = Math.max(42, Math.min(me.myskill.g - 15, 160));
         }
         if (me.myskill.h > 0) {
            rangeY = Math.max(40, Math.min(me.myskill.h - 10, 110));
         }
      }

      me.aQ = target;
      me.I = me.cx <= target.x ? 1 : -1;

      // 8. Move smoothly toward target (throttled to avoid packet spam / rubberband)
      if (Math.abs(me.cx - target.x) > rangeX || Math.abs(me.cy - target.y) > rangeY) {
         if (now >= nextMove) {
            moveStepToward(me, target.x, target.y, now);
            me.aQ = target;
            nextSkill = now + 60L;
         }
         return;
      }

      // 9. Execute attack when off cooldown and not locked in animation
      if (now >= nextSkill && me.skillPaint == null) {
         if (skill != null) {
            GameScr.gI().autoTsAttack(target);
            GameScr.gI().autoTsUseSkill(skill);
            long cd = skill.e > 0 ? Math.min((long)skill.e, 220L) : 110L;
            nextSkill = now + Math.max(110L, cd);
         } else {
            nextSkill = now + 80L;
         }
      }
   }

   private static void updateAttackInPlace(Char me, long now) {
      if (now < nextSkill || me.skillPaint != null) {
         return;
      }

      Skill skill = selectSkill(me, now);
      int range = AK_RANGE;
      if (skill != null && skill.g > 0) {
         range = Math.max(60, Math.min(skill.g, AK_RANGE));
      }

      Mob mob = me.aQ;
      if (!isValidTarget(mob) || Math.abs(me.cx - mob.x) > range || Math.abs(me.cy - mob.y) > range) {
         mob = nearestMobInRange(me, range);
      }

      if (mob == null) {
         return;
      }

      me.aQ = mob;
      me.I = me.cx <= mob.x ? 1 : -1;
      if (skill != null) {
         GameScr.gI().autoTsAttack(mob);
         GameScr.gI().autoTsUseSkill(skill);
         long cd = skill.e > 0 ? Math.min((long)skill.e, 220L) : 110L;
         nextSkill = now + Math.max(110L, cd);
      } else {
         nextSkill = now + 80L;
      }
   }

   private static void moveStepToward(Char me, int tx, int ty, long now) {
      me.bP = null;
      int dx = tx - me.cx;
      int dy = ty - me.cy;
      if (dx != 0) {
         me.I = dx > 0 ? 1 : -1;
      }

      int nx;
      int ny;
      if (Math.abs(dx) <= STEP_DIST && Math.abs(dy) <= STEP_DIST) {
         nx = tx;
         ny = ty;
      } else {
         if (dx > STEP_DIST) {
            nx = me.cx + STEP_DIST;
         } else if (dx < -STEP_DIST) {
            nx = me.cx - STEP_DIST;
         } else {
            nx = tx;
         }

         if (dy > STEP_DIST) {
            ny = me.cy + STEP_DIST;
         } else if (dy < -STEP_DIST) {
            ny = me.cy - STEP_DIST;
         } else {
            ny = ty;
         }
      }

      // Clamp inside valid map bounds
      if (TileMap.c > 48) {
         if (nx < 24) {
            nx = 24;
         } else if (nx > TileMap.c - 24) {
            nx = TileMap.c - 24;
         }
      }
      if (TileMap.d > 48) {
         if (ny < 24) {
            ny = 24;
         } else if (ny > TileMap.d - 24) {
            ny = TileMap.d - 24;
         }
      }

      me.cx = nx;
      me.cy = ny;
      me.D = 0;
      me.E = 0;
      Service.gI().g();
      nextMove = now + MOVE_DELAY_MS;
   }

   public static void paint(mGraphics g) {
      if (main.GameCanvas.panel != null && main.GameCanvas.panel.isShow) {
         return;
      }

      StringBuffer sb = new StringBuffer();
      if (enabled) {
         sb.append("TS");
         if (targetMobTemplateId >= 0) {
            sb.append("#").append(targetMobTemplateId);
         }
         sb.append(":").append(mobName(target));
      } else if (autoAttackInPlace) {
         sb.append("AK");
      }

      if (autoPick) {
         appendTag(sb, "Nhặt");
      }
      if (ModAFK.autoLogin) {
         appendTag(sb, "AL");
      }
      if (ModAFK.autoBeanPro) {
         appendTag(sb, "Đậu");
      }
      if (ModAFK.autoRevive) {
         appendTag(sb, "HS");
      }
      if (ModAFK.autoBuff) {
         appendTag(sb, "Buff");
      }
      if (ModAFK.autoItem) {
         appendTag(sb, "Item");
      }
      if (ModAFK.autoFusion) {
         appendTag(sb, "HT");
      }
      if (ModAFK.autoChat) {
         appendTag(sb, "Chat");
      }
      if (ModMenu.lowLag) {
         appendTag(sb, "XBG");
      }
      if (ModBoss.autoScanBoss) {
         appendTag(sb, "DòBoss");
      }
      Char me = Char.myCharz();
      if (me != null && me.bl) {
         appendTag(sb, "Đang tái tạo...");
      } else if (System.currentTimeMillis() - lastBean < 2000L) {
         appendTag(sb, "ăn đậu");
      }

      String text = sb.length() > 0 ? sb.toString() : "Mod: gõ 'mod'";
      mFont.c.drawString(g, text, 5, 55, 0, mFont.tahoma_7b_dark);
   }

   private static void appendTag(StringBuffer sb, String tag) {
      if (sb.length() > 0) {
         sb.append(" | ");
      }
      sb.append(tag);
   }

   private static boolean paused() {
      Char me = Char.myCharz();
      return me == null
         || Char.isLoadingMap
         || InfoDlg.b
         || ChatTextField.gI().b
         || ChatPopup.currChatPopup != null
         || me.statusMe == 14
         || me.statusMe == 5
         || me.cHP <= 0
         || me.ci
         || me.ch
         || me.cj
         || me.cE
         || me.bk
         || main.GameCanvas.menu.a;
   }

   private static boolean needBean(Char me) {
      return me.cHPFull > 0 && me.cHP <= me.cHPFull / 5 || me.cMPFull > 0 && me.cMP <= me.cMPFull / 5;
   }

   private static boolean alive(Mob mob) {
      return mob != null
         && !mob.Y
         && !mob.isInvisible()
         && mob.p != 0
         && mob.p != 1
         && mob.k > 0
         && mob.x > 0
         && mob.y > 0;
   }

   private static boolean isValidTarget(Mob mob) {
      return alive(mob) && (targetMobTemplateId < 0 || mob.C == targetMobTemplateId);
   }

   private static String mobName(Mob mob) {
      if (!alive(mob) || Mob.arrMobTemplate == null || mob.C < 0 || mob.C >= Mob.arrMobTemplate.length) {
         return "chờ quái";
      }

      MobTemplate template = Mob.arrMobTemplate[mob.C];
      if (template != null && template.type != null && template.type.length() > 0) {
         return template.type;
      }

      return "quái";
   }

   private static Mob nearestMob(Char me) {
      Mob best = null;
      long bestDist = Long.MAX_VALUE;

      for (int i = 0; i < GameScr.F.size(); ++i) {
         Object obj = GameScr.F.elementAt(i);
         if (obj instanceof Mob) {
            Mob mob = (Mob)obj;
            if (isValidTarget(mob)) {
               long dist = dist2(me.cx, me.cy, mob.x, mob.y);
               if (dist < bestDist) {
                  bestDist = dist;
                  best = mob;
               }
            }
         }
      }

      return best;
   }

   private static Mob nearestRespawnMob(Char me) {
      Mob best = null;
      long bestDist = Long.MAX_VALUE;

      for (int i = 0; i < GameScr.F.size(); ++i) {
         Object obj = GameScr.F.elementAt(i);
         if (obj instanceof Mob) {
            Mob mob = (Mob)obj;
            if (!mob.Y && (targetMobTemplateId < 0 || mob.C == targetMobTemplateId)) {
               int rx = mob.xFirst > 0 ? mob.xFirst : mob.x;
               int ry = mob.yFirst > 0 ? mob.yFirst : mob.y;
               if (rx > 0 && ry > 0) {
                  long dist = dist2(me.cx, me.cy, rx, ry);
                  if (dist < bestDist) {
                     bestDist = dist;
                     best = mob;
                  }
               }
            }
         }
      }

      return best;
   }

   private static Mob nearestMobInRange(Char me, int range) {
      Mob best = null;
      long bestDist = Long.MAX_VALUE;
      long maxDist2 = (long)range * (long)range;

      for (int i = 0; i < GameScr.F.size(); ++i) {
         Object obj = GameScr.F.elementAt(i);
         if (obj instanceof Mob) {
            Mob mob = (Mob)obj;
            if (isValidTarget(mob)) {
               long dist = dist2(me.cx, me.cy, mob.x, mob.y);
               if (dist <= maxDist2 && dist < bestDist) {
                  bestDist = dist;
                  best = mob;
               }
            }
         }
      }

      return best;
   }

   private static ItemMap nearestItem(Char me, long now) {
      ItemMap best = null;
      long maxDist2 = (long)PICK_RANGE * (long)PICK_RANGE;
      long bestDist = Long.MAX_VALUE;

      for (int i = 0; i < GameScr.vItemMap.size(); ++i) {
         Object obj = GameScr.vItemMap.elementAt(i);
         if (obj instanceof ItemMap) {
            ItemMap item = (ItemMap)obj;
            // Skip items owned by other players
            if (item.c != -1 && item.c != me.charID) {
               continue;
            }
            // Skip temporarily blacklisted item that failed to pick
            if (item.d == skipItemId && now < skipItemUntil) {
               continue;
            }
            if (item.template == null || item.template.a != 673) {
               long dist = dist2(me.cx, me.cy, item.a, item.b);
               if (dist <= maxDist2 && dist < bestDist) {
                  bestDist = dist;
                  best = item;
               }
            }
         }
      }

      return best;
   }

   private static boolean pickItem(Char me, ItemMap item, long now) {
      if (Math.abs(me.cx - item.a) > PICK_USE || Math.abs(me.cy - item.b) > PICK_USE) {
         if (now >= nextMove) {
            moveStepToward(me, item.a, item.b, now);
         }
         return false;
      }

      if (item.d == lastPickItemId) {
         ++pickFailCount;
         if (pickFailCount >= 4) {
            skipItemId = item.d;
            skipItemUntil = now + 8000L;
            lastPickItemId = -1;
            pickFailCount = 0;
            return true;
         }
      } else {
         lastPickItemId = item.d;
         pickFailCount = 1;
      }

      me.a((Object)item);
      GameScr.gI().autoTsPick();
      return true;
   }

   private static long dist2(int x1, int y1, int x2, int y2) {
      long dx = (long)x1 - (long)x2;
      long dy = (long)y1 - (long)y2;
      return dx * dx + dy * dy;
   }

   private static Skill selectSkill(Char me, long now) {
      Skill current = me.myskill;
      Skill[] bar = main.GameCanvas.isTouch ? GameScr.aP : GameScr.aO;
      if (current != null && inBar(bar, current) && usable(me, current, now)) {
         return current;
      }

      if (bar != null) {
         for (int i = 0; i < bar.length; ++i) {
            Skill skill = bar[i];
            if (usable(me, skill, now)) {
               return skill;
            }
         }
      }

      return null;
   }

   private static boolean inBar(Skill[] bar, Skill skill) {
      if (bar == null || skill == null) {
         return false;
      }

      for (int i = 0; i < bar.length; ++i) {
         if (bar[i] == skill) {
            return true;
         }
      }

      return false;
   }

   private static boolean usable(Char me, Skill skill, long now) {
      if (skill == null || skill.template == null) {
         return false;
      }

      int id = skill.template.id;
      // Exclude recovery/buff/special skills from normal attack rotation:
      // 6=Trị thương, 7=Kame/special, 8=Tái tạo, 10=Quả cầu, 11=Makankosappo,
      // 13=Biến khỉ, 14=Tự sát, 19=Khiên, 21=Huýt sáo, 23=Trói
      if (id == 6 || id == 7 || id == 8 || id == 10 || id == 11 || id == 13 || id == 14 || id == 19 || id == 21 || id == 23) {
         return false;
      }

      return isSkillReady(me, skill, now);
   }
}
