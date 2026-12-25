package nro;

public final class AutoTs {
   private static boolean enabled;
   public static boolean autoAttackInPlace = false;
   public static boolean autoPick = false;
   public static int targetMobTemplateId = -1;
   private static long nextSkill;
   private static long nextBean;
   private static long nextPick;
   private static long lastBean;
   private static Mob target;
   private static final int PICK_RANGE = 120;
   private static final int PICK_USE = 40;
   private static final int MOVE_RANGE = 80;
   private static final int AK_RANGE = 140;
   private static final int STEP_DIST = 60;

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

   public static boolean isSkillReady(Char me, Skill skill, long now) {
      if (skill == null || skill.template == null) {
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

      // Wait for Tái tạo năng lượng (me.bl) to finish or fill HP & MP before attacking/moving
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

      if ((enabled || autoPick) && now >= nextPick) {
         ItemMap item = nearestItem(me);
         if (item != null) {
            pickItem(me, item);
            nextPick = now + 350L;
            if (enabled) {
               return;
            }
         } else {
            nextPick = now + 250L;
         }
      }

      if (autoAttackInPlace && !enabled) {
         updateAttackInPlace(me, now);
         return;
      }

      if (!enabled) {
         return;
      }

      if (now >= nextBean && needBean(me)) {
         if (me.M()) {
            lastBean = now;
            nextBean = now + 10000L;
         } else {
            nextBean = now + 1000L;
         }

         return;
      }

      if (target == null || !alive(target) || (targetMobTemplateId >= 0 && target.C != targetMobTemplateId)) {
         target = nearestMob(me);
         nextSkill = 0L;
      }

      if (target == null) {
         return;
      }

      me.aQ = target;
      if (Math.abs(me.cx - target.x) > MOVE_RANGE || Math.abs(me.cy - target.y) > MOVE_RANGE) {
         moveStepToward(me, target.x, target.y);
         me.aQ = target;
         nextSkill = now + 80L;
         return;
      }

      if (now >= nextSkill) {
         Skill skill = selectSkill(me, now);
         if (skill != null) {
            GameScr.gI().autoTsAttack(target);
            GameScr.gI().autoTsUseSkill(skill);
            long cd = skill.e > 0 ? Math.min((long)skill.e, 250L) : 120L;
            nextSkill = now + Math.max(120L, cd);
         } else {
            nextSkill = now + 80L;
         }
      }
   }

   private static void updateAttackInPlace(Char me, long now) {
      if (now < nextSkill) {
         return;
      }

      Mob mob = me.aQ;
      if (!alive(mob) || Math.abs(me.cx - mob.x) > AK_RANGE || Math.abs(me.cy - mob.y) > AK_RANGE
         || (targetMobTemplateId >= 0 && mob.C != targetMobTemplateId)) {
         mob = nearestMobInRange(me, AK_RANGE);
      }

      if (mob == null) {
         return;
      }

      me.aQ = mob;
      Skill skill = selectSkill(me, now);
      if (skill != null) {
         GameScr.gI().autoTsAttack(mob);
         GameScr.gI().autoTsUseSkill(skill);
         long cd = skill.e > 0 ? Math.min((long)skill.e, 250L) : 120L;
         nextSkill = now + Math.max(120L, cd);
      } else {
         nextSkill = now + 80L;
      }
   }

   private static void moveStepToward(Char me, int tx, int ty) {
      me.bP = null;
      int dx = tx - me.cx;
      int dy = ty - me.cy;
      if (Math.abs(dx) <= STEP_DIST && Math.abs(dy) <= STEP_DIST) {
         me.cx = tx;
         me.cy = ty;
      } else {
         if (dx > STEP_DIST) {
            me.cx += STEP_DIST;
         } else if (dx < -STEP_DIST) {
            me.cx -= STEP_DIST;
         } else {
            me.cx = tx;
         }

         if (dy > STEP_DIST) {
            me.cy += STEP_DIST;
         } else if (dy < -STEP_DIST) {
            me.cy -= STEP_DIST;
         } else {
            me.cy = ty;
         }
      }
      Service.gI().g();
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
         || main.GameCanvas.menu.a;
   }

   private static boolean needBean(Char me) {
      return me.cHPFull > 0 && me.cHP <= me.cHPFull / 5 || me.cMPFull > 0 && me.cMP <= me.cMPFull / 5;
   }

   private static boolean alive(Mob mob) {
      return mob != null && mob.p != 0 && mob.p != 1 && mob.k > 0;
   }

   private static String mobName(Mob mob) {
      if (!alive(mob) || Mob.arrMobTemplate == null || mob.C < 0 || mob.C >= Mob.arrMobTemplate.length) {
         return "không";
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
            if (alive(mob) && (targetMobTemplateId < 0 || mob.C == targetMobTemplateId)) {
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

   private static Mob nearestMobInRange(Char me, int range) {
      Mob best = null;
      long bestDist = Long.MAX_VALUE;
      long maxDist2 = (long)range * (long)range;

      for (int i = 0; i < GameScr.F.size(); ++i) {
         Object obj = GameScr.F.elementAt(i);
         if (obj instanceof Mob) {
            Mob mob = (Mob)obj;
            if (alive(mob) && (targetMobTemplateId < 0 || mob.C == targetMobTemplateId)) {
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

   private static ItemMap nearestItem(Char me) {
      ItemMap best = null;
      long maxDist2 = (long)PICK_RANGE * (long)PICK_RANGE;
      long bestDist = Long.MAX_VALUE;

      for (int i = 0; i < GameScr.vItemMap.size(); ++i) {
         Object obj = GameScr.vItemMap.elementAt(i);
         if (obj instanceof ItemMap) {
            ItemMap item = (ItemMap)obj;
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

   private static void pickItem(Char me, ItemMap item) {
      if (Math.abs(me.cx - item.a) > PICK_USE || Math.abs(me.cy - item.b) > PICK_USE) {
         moveStepToward(me, item.a, item.b);
         if (Math.abs(me.cx - item.a) > PICK_USE || Math.abs(me.cy - item.b) > PICK_USE) {
            return;
         }
      }

      me.a((Object)item);
      GameScr.gI().autoTsPick();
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
