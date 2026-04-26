package uax.guillermo.sanchez.perez.myplacesapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {

    private static final String PREF_NAME = "MyPlacesPreferences";
    private static final String KEY_SOLO_FAVORITOS = "key_solo_favoritos";
    private static final String KEY_ORDENAR_AZ = "key_ordenar_az"; // "es" o "en"
    private final SharedPreferences preferencias;

    public PrefsManager(Context context) {
        preferencias = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void setSoloFavoritos(boolean activo) {
        preferencias.edit().putBoolean(KEY_SOLO_FAVORITOS, activo).apply();
    }

    public boolean getSoloFavoritos() {
        return preferencias.getBoolean(KEY_SOLO_FAVORITOS, false); // false por defecto
    }

    public void setOrdenarAZ(boolean activo) {
        preferencias.edit().putBoolean(KEY_ORDENAR_AZ, activo).apply();
    }

    public boolean getOrdenarAZ() {
        return preferencias.getBoolean(KEY_ORDENAR_AZ, false); // false por defecto
    }

}


