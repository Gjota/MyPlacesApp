package uax.guillermo.sanchez.perez.myplacesapp.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import uax.guillermo.sanchez.perez.myplacesapp.model.Place;

@Database(entities = {Place.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    public abstract PlaceDao placeDao();
    private static AppDatabase instance;

    // Patrón Singleton. Solo una instancia de la base de datos para toda la App
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "place_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
