package de.tjorven.particle;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.util.Vector;

public class ParticleRunnable implements Consumer<ScheduledTask> {

  private final Location basePosition;
  private final World world;
  private final List<Vector> points = new ArrayList<>();
  private int currentIndex = 0;

  public ParticleRunnable(FileConfiguration config) {
    String worldName = Objects.requireNonNull(config.getString("crate-position.world"));
    this.world = Bukkit.getWorld(worldName);

    double baseX = config.getDouble("crate-position.x");
    double baseY = config.getDouble("crate-position.y");
    double baseZ = config.getDouble("crate-position.z");
    this.basePosition = new Location(this.world, baseX, baseY, baseZ);

    System.out.println(this.basePosition);

    double xFrom = config.getDouble("crate-position.x-from");
    double xTo = config.getDouble("crate-position.x-to");
    double zFrom = config.getDouble("crate-position.z-from");
    double zTo = config.getDouble("crate-position.z-to");
    double rotationDeg = config.getDouble("crate-position.rotation-deg");
    double rad = Math.toRadians(rotationDeg);

    // Generierung der vier Kanten des Rechtecks (Schrittweite 0.2 für Partikeldichte)
    this.generateEdge(xFrom, zFrom, xTo, zFrom, rad); // Vorne
    this.generateEdge(xTo, zFrom, xTo, zTo, rad);     // Rechts
    this.generateEdge(xTo, zTo, xFrom, zTo, rad);     // Hinten
    this.generateEdge(xFrom, zTo, xFrom, zFrom, rad); // Links
  }

  private void generateEdge(double x1, double z1, double x2, double z2, double rad) {
    double distance = Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(z2 - z1, 2));
    double steps = distance / 0.2; // Partikel alle 0.2 Blöcke

    for (int i = 0; i < steps; i++) {
      double t = (double) i / steps;
      double x = x1 + t * (x2 - x1);
      double z = z1 + t * (z2 - z1);

      double rotatedX = x * Math.cos(rad) - z * Math.sin(rad);
      double rotatedZ = x * Math.sin(rad) + z * Math.cos(rad);

      this.points.add(new Vector(rotatedX, 0, rotatedZ));
    }
  }

  @Override
  public void accept(ScheduledTask task) {
    if (this.points.isEmpty() || this.world == null) {
      return;
    }

    int index = (this.currentIndex) % this.points.size();
    Location loc = this.basePosition.clone().add(this.points.get(index));

    System.out.println("Spawning at loc: "+ loc);

    this.world.spawnParticle(Particle.SOUL_FIRE_FLAME, loc, 1, 0.02, 0.02, 0.02, 0);

    this.currentIndex = (this.currentIndex + 2) % this.points.size();
  }
}