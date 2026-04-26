package uax.guillermo.sanchez.perez.myplacesapp.ui.activities;

import android.util.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import uax.guillermo.sanchez.perez.myplacesapp.R;
import uax.guillermo.sanchez.perez.myplacesapp.model.Place;
import uax.guillermo.sanchez.perez.myplacesapp.ui.fragments.PlaceDeleteFragment;
import uax.guillermo.sanchez.perez.myplacesapp.viewmodel.PlaceViewModel;


public class CreatePlaceActivity extends AppCompatActivity implements OnMapReadyCallback {

    private EditText txtTituloCreate, txtDescripcionCreate;
    private Button btGuardarCreate, btMarcarUbicacionCreate, btUbicacionActualCreate;
    private ImageButton btFavCreate;
    private boolean isFavorito = false;
    private Place nuevaPlace; // Variable para guardar la nueva ubicación
    private PlaceViewModel viewModel;
    private SupportMapFragment supportMapFragment;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LatLng ubicacionSeleccionada, ubicacionTemporal;
    private Marker marcadorRojo, marcadorAzul;

    // Código para identificar la petición de permiso de ubicación
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 101;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_place);

        configurarView();
        configurarMap();
        configurarListeners();
        configurarViewModel();
        configurarClienteServiciosDeUbicacion();

    }

    private void configurarView() {
        txtTituloCreate = findViewById(R.id.txtTituloCreate);
        txtDescripcionCreate = findViewById(R.id.txtDescripcionCreate);
        btGuardarCreate = findViewById(R.id.btGuardarCreate);
        btMarcarUbicacionCreate = findViewById(R.id.btMarcarUbicacionCreate);
        btUbicacionActualCreate = findViewById(R.id.btUbicacionActualCreate);
        btFavCreate = findViewById(R.id.btFavCreate);
    }

    private void configurarMap() {

        supportMapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragmentCreate);

        //el supportMapFragment busca el mapa de google de forma asincrona, cuando termine, esto llamara al metodo onMapReady()
        if(supportMapFragment != null)
            supportMapFragment.getMapAsync(this);
    }

    private void configurarListeners() {

        btFavCreate.setOnClickListener(this::onFavClick);

        btGuardarCreate.setOnClickListener(this::onSaveClick);

        btMarcarUbicacionCreate.setOnClickListener(this::onUpdatePlaceLocationClick);

        btUbicacionActualCreate.setOnClickListener(this::onShowMyLocationClick);

        txtTituloCreate.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {}
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                comprobarEstadoBtGuardado();
            }
        });
    }

    private void configurarViewModel() {
        viewModel = new ViewModelProvider(this).get(PlaceViewModel.class);
    }

    private void configurarClienteServiciosDeUbicacion(){
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }

    private void actualizarIconoFav() {
        btFavCreate.setImageResource(isFavorito ? R.drawable.ic_fav : R.drawable.ic_no_fav);
    }

    //Mapa
    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;

        googleMap.setOnMapClickListener(this::onMapClick);

        //para poner controles de zoom en el mapa
        googleMap.getUiSettings().setZoomControlsEnabled(true);
    }

    //metodos de los listeners

    private void onMapClick(LatLng ubicacion) {
        ubicacionTemporal = ubicacion;

        //gestionamos el marcador azul (marcador temporal)
        if (marcadorAzul != null)
            marcadorAzul.remove(); //si ya hay un marcador azul(ya hemos hecho click) lo quitamos (solo queremos un marcador)

        //ponemos el marcador temporal azul en la ubicación señalada por el usuario
        marcadorAzul = googleMap.addMarker(new MarkerOptions().position(ubicacionTemporal).icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)).title("Nueva Ubicación"));

        //habilitamos el botón para poder congirmar esa ubicación (si no hay ubicación temporal lo queremos deshabilitado)
        btMarcarUbicacionCreate.setEnabled(true);
    }

    private void onFavClick(View v) {
        isFavorito = !isFavorito;
        actualizarIconoFav();
    }

    private void onSaveClick(View v) {

        nuevaPlace = new Place(
                txtTituloCreate.getText().toString(),
                txtDescripcionCreate.getText().toString(),
                isFavorito,
                ubicacionSeleccionada.latitude,
                ubicacionSeleccionada.longitude);

        //no guardamos la ubicación (latitud, longitud) nueva porque si la hemos cambiado en el mapa ya está actualizada y dentro del objeto placeActual(y si no, no necesitamos actualizar esa parte)
        viewModel.addPlace(nuevaPlace);

        android.util.Log.d("CREATE PLACE", nuevaPlace.toString());

        Toast.makeText(this, "Nueva ubicación creada con éxito", Toast.LENGTH_SHORT).show();

        finish();
    }

    private void onUpdatePlaceLocationClick(View v) {

        if(ubicacionTemporal != null){

            //quitamos los marcadores, el antiguo marcador rojo y el temporal azul
            if(marcadorRojo != null) marcadorRojo.remove();
            if(marcadorAzul != null) marcadorAzul.remove();

            //ponemos el nuevo marcador rojo de la nueva ubicación seleccionada y guardada por el usuario
            marcadorRojo = googleMap.addMarker(new MarkerOptions().position(ubicacionTemporal).title("Nueva ubicación"));

            //movemos la camara del mapa a la nueva ubicación guardada
            googleMap.animateCamera(CameraUpdateFactory.newLatLng(ubicacionTemporal));

            //pasamos a ubicación seleccionada reseteamos al estado inicial
            ubicacionSeleccionada = ubicacionTemporal;
            ubicacionTemporal = null;

            comprobarEstadoBtGuardado();
        }

    }
    private void onShowMyLocationClick(View v) {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            if (googleMap != null) {
                googleMap.setMyLocationEnabled(true); // Muestra el punto azul

                /* Se realiza la solicitud para obtener la ultima ubicación conocida con getlastlocation() y manejamos la respuesta con el addonsuccesslistener() Mover cámara a la última posición conocida al iniciar
                 * Esto recibe on objeto location con las cordenadas de latitud y longitud de la ubicación
                 * */
                fusedLocationClient.getLastLocation().addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            //con el objeto location (que rara vez suele ser null), guardamos en un objeto LatLng la información de latitud y longitud
                            LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                            //Movemos la camara a la ubicación
                            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));
                        }
                    }
                });
            }
        } else {
            // Si no tenemos permiso para acceder a la ubicación
            pedirPermisoUbicacion();
        }

    }

    private void pedirPermisoUbicacion() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
    }

    private void comprobarEstadoBtGuardado() {

        String titulo = txtTituloCreate.getText().toString().trim(); //para comprobar que el titulo no son espacios vacíos
        boolean isTituloValido = !titulo.isEmpty();
        boolean isUbicacionValida = ubicacionSeleccionada != null;

        btGuardarCreate.setEnabled(isTituloValido && isUbicacionValida);
    }

}
