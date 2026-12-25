package nro;

public final class AutoTs {
   private static boolean enabled;
   private static long nextSkill;
   private static long nextBean;
   private static long nextPick;
   private static long lastBean;
   private static Mob target;
   private static final int PICK_RANGE = 120;
   private static final int PICK_USE = 40;
   private static final int MOVE_RANGE = 80;
   private static final int STEP_DIST = 60;

   private AutoTs() {
   }

   public static void toggle() {
      setEnabled(!enabled);
   }

   public static void setEnabled(boolean value) {
      enabled = value;
      if (!enabled) {
         target = null;
      }

      if (GameScr.info1 != null) {
         GameScr.info1.a(enabled ? "Auto TS: BẬT" : "Auto TS: TẮT", 0);
      }
   }

   public static void update() {
      if (!enabled || paused()) {
         return;
      }

      Char me = Char.myCharz();
      long now = System.currentTimeMillis();

      if (now >= nextBean && needBean(me)) {
         if (me.M()) {
            lastBean = now;
            nextBean = now + 10000L;
         } else {
            nextBean = now + 1000L;
         }

         return;
      }

      if (now >= nextPick) {
         ItemMap item = nearestItem(me);
         if (item != null) {
            pickItem(me, item);
            nextPick = now + 350L;
            return;
         }

         nextPick = now + 250L;
      }

      if (target == null || !alive(target)) {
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
      String text;
      if (!enabled) {
         text = "TS: TẮT";
      } else {
         text = "TS: BẬT | " + mobName(target);
         if (System.currentTimeMillis() - lastBean < 2000L) {
            text = text + " | đậu";
         }
      }

      mFont.c.drawString(g, text, 5, 5, 0, mFont.tahoma_7b_dark);
   }

   private static boolean paused() {
      Char me = Char.myCharz();
      return me == null
         || Char.isLoadingMap
         || InfoDlg.b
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
            if (alive(mob)) {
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
      if (id == 10 || id == 11 || id == 14 || id == 23 || id == 7) {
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
}
