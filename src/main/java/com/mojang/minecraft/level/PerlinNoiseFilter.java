package com.mojang.minecraft.level;

import java.util.Random;

public class PerlinNoiseFilter {
   Random random = new Random();
   int seed = this.random.nextInt();
   int levels = 0;
   int fuzz = 16;

   public PerlinNoiseFilter(int levels) {
      this.levels = levels;
   }

   public int[] read(int width, int height) {
      Random random = new Random();
      int[] tmp = new int[width * height];
      int level = this.levels;
      int step = width >> level;

      for (int y = 0; y < height; y += step) {
         for (int x = 0; x < width; x += step) {
            tmp[x + y * width] = (random.nextInt(256) - 128) * this.fuzz;
         }
      }

      for (int stepx = width >> level; stepx > 1; stepx /= 2) {
         int val = 256 * (stepx << level);
         int ss = stepx / 2;

         for (int y = 0; y < height; y += stepx) {
            for (int x = 0; x < width; x += stepx) {
               int ul = tmp[(x + 0) % width + (y + 0) % height * width];
               int ur = tmp[(x + stepx) % width + (y + 0) % height * width];
               int dl = tmp[(x + 0) % width + (y + stepx) % height * width];
               int dr = tmp[(x + stepx) % width + (y + stepx) % height * width];
               int m = (ul + dl + ur + dr) / 4 + random.nextInt(val * 2) - val;
               tmp[x + ss + (y + ss) * width] = m;
            }
         }

         for (int y = 0; y < height; y += stepx) {
            for (int x = 0; x < width; x += stepx) {
               int c = tmp[x + y * width];
               int r = tmp[(x + stepx) % width + y * width];
               int d = tmp[x + (y + stepx) % width * width];
               int mu = tmp[(x + ss & width - 1) + (y + ss - stepx & height - 1) * width];
               int ml = tmp[(x + ss - stepx & width - 1) + (y + ss & height - 1) * width];
               int m = tmp[(x + ss) % width + (y + ss) % height * width];
               int u = (c + r + m + mu) / 4 + random.nextInt(val * 2) - val;
               int l = (c + d + m + ml) / 4 + random.nextInt(val * 2) - val;
               tmp[x + ss + y * width] = u;
               tmp[x + (y + ss) * width] = l;
            }
         }
      }

      int[] result = new int[width * height];

      for (int y = 0; y < height; y++) {
         for (int x = 0; x < width; x++) {
            result[x + y * width] = tmp[x % width + y % height * width] / 512 + 128;
         }
      }

      return result;
   }
}
