package nro;

public final class ItemOption {
   public int param;
   public byte activeCard;
   public ItemOptionTemplate optionTemplate;

   public ItemOption() {
   }

   public ItemOption(int var1, int var2) {
      if (var1 == 22) {
         var1 = 6;
         var2 *= 1000;
      }

      if (var1 == 23) {
         var1 = 7;
         var2 *= 1000;
      }

      this.param = var2;
      if (GameScr.gI().iOptionTemplates != null && var1 >= 0 && var1 < GameScr.gI().iOptionTemplates.length) {
         this.optionTemplate = GameScr.gI().iOptionTemplates[var1];
      }
   }

   public String getOptionString() {
      if (this.optionTemplate == null || this.optionTemplate.type == null) {
         return String.valueOf(this.param);
      }
      return Util.replace(this.optionTemplate.type, "#", String.valueOf(this.param));
   }
}
