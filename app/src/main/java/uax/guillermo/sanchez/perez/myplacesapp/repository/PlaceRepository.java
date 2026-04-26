package uax.guillermo.sanchez.perez.myplacesapp.repository;


import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import uax.guillermo.sanchez.perez.myplacesapp.data.AppDatabase;
import uax.guillermo.sanchez.perez.myplacesapp.data.PlaceDao;
import uax.guillermo.sanchez.perez.myplacesapp.model.Place;
public class PlaceRepository {

    private final PlaceDao placeDao;

    //executorservice trabaja en segundo plano
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    //pedimos la Application para poder abrir la base de datos
    public PlaceRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        placeDao = database.placeDao();
    }

    // Room nos da un LiveData que siempre está vigilando la DB. sobre esta lista realizaremos el filtrado con las preferencias del usuario.
    public LiveData<List<Place>> getPlaces(boolean soloFavoritos, boolean ordenarAZ) {
        if(soloFavoritos){
            //si es favorito, preguntamos si también hay que ordenar alfabeticamente
            return ordenarAZ ? placeDao.getFavPlacesOrder() : placeDao.getFavPlaces();
        } else {
            //como no es favorito, preguntamos si hay que ordenar alfabeticamente
            return ordenarAZ ? placeDao.getAllPlacesOrder() : placeDao.getAllPlaces();
        }
    }

    // No podemos tocar la DB en el hilo principal (UI), así que usamos el executor para realizar las acciones en segundo plano
    public void addPlace(Place place) {
        executor.execute(() -> placeDao.insert(place));
    }

    public void updatePlace(Place place) {
        executor.execute(() -> placeDao.update(place));
    }

    public void deletePlace(Place place) {
        executor.execute(() -> placeDao.delete(place));
    }

    public void updateFavorite(int id, boolean fav) {
        executor.execute(() -> placeDao.updateFavorite(id, fav));
    }

    public LiveData<Place> getPlaceById(int id){
        return placeDao.getPlaceById(id);
    }


}
