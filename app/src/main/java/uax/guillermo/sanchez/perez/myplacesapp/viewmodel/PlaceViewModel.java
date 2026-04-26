package uax.guillermo.sanchez.perez.myplacesapp.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import uax.guillermo.sanchez.perez.myplacesapp.model.Place;
import uax.guillermo.sanchez.perez.myplacesapp.repository.PlaceRepository;
import java.util.List;
import java.util.UUID;

public class PlaceViewModel extends AndroidViewModel {

    private final PlaceRepository repository;

    public PlaceViewModel(@NonNull Application application) {
        super(application);
        // Inicializamos el repositorio pasándole la aplicación
        repository = new PlaceRepository(application);

    }

    // Retorna la lista que la Activity observará
    public LiveData<List<Place>> getPlaces(boolean soloFavoritos, boolean ordenarAZ) {
        // Obtenemos el LiveData directamente del repositorio (que viene de room) y lo filtramos
        return repository.getPlaces(soloFavoritos,ordenarAZ);
    }

    // Delegamos la responsabilidad de guardar, borrar, actualizar al repositorio
    public void addPlace(Place  place) {
        repository.addPlace(place);
    }
    public void updatePlace(Place place) {
        repository.updatePlace(place);
    }

    public void deletePlace(Place place) {
        repository.deletePlace(place);
    }

    public void updateFavorite(int id, boolean fav) {
        repository.updateFavorite(id, fav);
    }

    public LiveData<Place> getPlaceById(int id){
        return repository.getPlaceById(id);
    }
}
