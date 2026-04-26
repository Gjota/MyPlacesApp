package uax.guillermo.sanchez.perez.myplacesapp.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;
import uax.guillermo.sanchez.perez.myplacesapp.model.Place;

@Dao
public interface PlaceDao {

    @Insert
    void insert(Place place);

    @Update
    void update(Place place);

    @Delete
    void delete(Place place);

    //Este nos permite actualizar la ubicación como favorita o en su defecto desmarcarla de forma independiente
    @Query("UPDATE place_table SET isFavorito = :fav WHERE id = :id")
    void updateFavorite(int id, boolean fav);

    @Query("DELETE FROM place_table")
    void deleteAll();

    @Query("SELECT * FROM place_table WHERE id =:id")
    LiveData<Place> getPlaceById(int id);

    @Query("SELECT * FROM place_table ORDER BY id DESC")
    LiveData<List<Place>> getAllPlaces(); // LiveData avisará automáticamente cuando algo cambie en la lista de los lugares guardados.

    //Estos son para aplicar los filtros de favoritos y el orden alfabetico (haciendolo desde room somos más eficientes y el código es más limpio)

    //solo favoritos orden normal
    @Query("SELECT * FROM place_table WHERE isFavorito = 1 ORDER BY id DESC")
    LiveData<List<Place>> getFavPlaces();

    //todos orden alfabetico
    @Query("SELECT * FROM place_table ORDER BY titulo ASC")
    LiveData<List<Place>> getAllPlacesOrder();

    //solo favoritos orden alfabetico
    @Query("SELECT * FROM place_table WHERE isFavorito = 1 ORDER BY titulo ASC")
    LiveData<List<Place>> getFavPlacesOrder();

}
