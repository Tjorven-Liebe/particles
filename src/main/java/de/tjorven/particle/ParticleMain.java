package de.tjorven.particle;

import java.io.File;
import java.util.concurrent.TimeUnit;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ParticleMain extends JavaPlugin {

  @Override
  public void onEnable() {
    this.reloadConfig();
    YamlConfiguration config = YamlConfiguration.loadConfiguration(
        new File("plugins/particles/config.yml"));

    Bukkit.getAsyncScheduler()
        .runAtFixedRate(this, new ParticleRunnable(config), 100, 100,
            TimeUnit.MILLISECONDS);
  }
}
