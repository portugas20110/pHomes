package phomes;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.HashMap;
import java.util.Map;

public class Home {

    private String nome;
    private int indice;
    private Location local;

    public Home(String nome, int indice, Location local) {
        this.nome = nome;
        this.indice = indice;
        this.local = local;
    }

    public Map<String, Object> paraMapa() {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("nome", nome);
        mapa.put("indice", indice);
        mapa.put("mundo", local == null || local.getWorld() == null ? "" : local.getWorld().getName());
        mapa.put("x", local == null ? 0 : local.getX());
        mapa.put("y", local == null ? 0 : local.getY());
        mapa.put("z", local == null ? 0 : local.getZ());
        mapa.put("yaw", local == null ? 0 : local.getYaw());
        mapa.put("pitch", local == null ? 0 : local.getPitch());
        return mapa;
    }

    public static Home deMapa(Map<?, ?> mapa) {
        try {
            String nome = String.valueOf(mapa.get("nome"));
            int indice = Integer.parseInt(String.valueOf(mapa.get("indice")));
            World mundo = Bukkit.getWorld(String.valueOf(mapa.get("mundo")));
            if (mundo == null) {
                return new Home(nome, indice, null);
            }
            double x = Double.parseDouble(String.valueOf(mapa.get("x")));
            double y = Double.parseDouble(String.valueOf(mapa.get("y")));
            double z = Double.parseDouble(String.valueOf(mapa.get("z")));
            float yaw = Float.parseFloat(String.valueOf(mapa.get("yaw")));
            float pitch = Float.parseFloat(String.valueOf(mapa.get("pitch")));
            return new Home(nome, indice, new Location(mundo, x, y, z, yaw, pitch));
        } catch (Exception erro) {
            return null;
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getIndice() {
        return indice;
    }

    public void setIndice(int indice) {
        this.indice = indice;
    }

    public Location getLocal() {
        return local;
    }

    public void setLocal(Location local) {
        this.local = local;
    }
}

