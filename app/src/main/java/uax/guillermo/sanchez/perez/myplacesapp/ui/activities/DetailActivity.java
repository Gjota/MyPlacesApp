package uax.guillermo.sanchez.perez.myplacesapp.ui.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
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

public class DetailActivity extends AppCompatActivity implements OnMapReadyCallback {


    private EditText txtTituloDetail, txtDescripcionDetail;
    private Button btGuardarDetail, btActulizarUbicacionDetail, btUbicacionActualDetail, btDesplegarMapa;
    private ImageButton btFavDetail, btDeleteDetail;
    private boolean showMap = false;
    private boolean isFavorito = false; //para marcar favorito sin usar bbdd cuando cambie
    private Place placeActual; // Variable para guardar la ubicación de la que estamos viendo detalles/editando
    private PlaceViewModel viewModel;
    private SupportMapFragment supportMapFragment;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LatLng ubicacionActual, ubicacionTemporal;
    private Marker marcadorRojo, marcadorAzul;

    // Código para identificar la petición de permiso de ubicación
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        viewModel = new ViewModelProvider(this).get(PlaceViewModel.class);

        //recuperamos los datos de la ubicación, si falla cerramos la actividad
        if (getIntent().hasExtra("PLACE_DETAIL")) {
            /* Para hacerlo con ID en el intent
            int placeId = getIntent().getIntExtra("PLACE_ID",-1);
            if(placeId != -1){
                viewModel.getPlaceById(placeId).observe(this, place ->{
                //aqui hacemos lo que queramos con la place
                    txtTituloDetail = findViewById(R.id.txtTituloDetail);
                    txtDescripcionDetail = findViewById(R.id.txtDescripcionDetail);
                    txtTituloDetail.setText(place.getTitulo());
                    txtDescripcionDetail.setText(place.getDescripcion());
                    etc
            }
            */
            placeActual = (Place) getIntent().getSerializableExtra("PLACE_DETAIL"); //nos ahorramos la llamada a la base de datos y el código es mucho mas limpio (ninguna otra fuente va a actualizar o tocar el objeto por otra parte así que no va a cambiar)

        } else {
            //Si falla al recuperar los datos, cerramos y volvemos al MainActivity
            finish();
            return;
        }

        configurarView();
        configurarMap();
        configurarListeners();
        configurarViewModel();
        configurarClienteServiciosDeUbicacion();
        insertarDatos();

    }

    //vinculamos la vista y configuramos los textos, botones, etc
    private void configurarView() {
        txtTituloDetail = findViewById(R.id.txtTituloDetail);
        txtDescripcionDetail = findViewById(R.id.txtDescripcionDetail);
        btGuardarDetail = findViewById(R.id.btGuardarDetail);
        btActulizarUbicacionDetail = findViewById(R.id.btActulizarUbicacionDetail);
        btDeleteDetail = findViewById(R.id.btDeleteDetail);
        btUbicacionActualDetail = findViewById(R.id.btUbicacionActualDetail);
        btDesplegarMapa = findViewById(R.id.btDesplegarMapa);
        btFavDetail = findViewById(R.id.btFavDetail);
    }

    private void configurarMap() {
        supportMapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragmentDetail);
        //el supportMapFragment busca el mapa de google de forma asincrona, cuando termine, esto llamara al metodo onMapReady()
        if(supportMapFragment != null)
            supportMapFragment.getMapAsync(this);
    }

    private void configurarListeners() {
        btFavDetail.setOnClickListener(this::onFavClick);
        btDeleteDetail.setOnClickListener(this::onDeleteClick);
        btGuardarDetail.setOnClickListener(this::onSaveClick);
        btActulizarUbicacionDetail.setOnClickListener(this::onUpdatePlaceLocationClick);
        btUbicacionActualDetail.setOnClickListener(this::onShowMyLocationClick);
        btDesplegarMapa.setOnClickListener(this::onShowMapclick);
    }

    private void insertarDatos() {
        txtTituloDetail.setText(placeActual.getTitulo());
        txtDescripcionDetail.setText(placeActual.getDescripcion());
        isFavorito = placeActual.isFavorito();
        actualizarIconoFav();
    }

    private void configurarViewModel() {
        viewModel = new ViewModelProvider(this).get(PlaceViewModel.class);
    }

    private void configurarClienteServiciosDeUbicacion(){
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }

    private void actualizarIconoFav() {
        btFavDetail.setImageResource(isFavorito ? R.drawable.ic_fav : R.drawable.ic_no_fav);
    }

    //Mapa
    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        ubicacionActual = new LatLng(placeActual.getLatitud(), placeActual.getLongitud());

        //ponemos el marcador en rojo de la ubicación actual guardada en al aabase de datos
        marcadorRojo = googleMap.addMarker(new MarkerOptions().position(ubicacionActual).title(placeActual.getTitulo()));

        //movemos la camara del mapa a la posicion del marcador
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ubicacionActual, 15));

        //ponemos el listener del mapa dentro del onMapReady para asegurarnos de que el mapa se ha cargado y no es nulo (porque el mapa se carga de forma asincrona)
        googleMap.setOnMapClickListener(this::onMapClick);

        //para poner controles de zoom en el mapa
        googleMap.getUiSettings().setZoomControlsEnabled(true);
    }

    //metodos de los listeners

    private void onMapClick(LatLng ubicacion) {
        ubicacionTemporal = ubicacion;

        //gestionamos el marcador axul (marcador temporal)
        if (marcadorAzul != null)
            marcadorAzul.remove(); //si ya hay un marcador azul(ya hemos hecho click) lo quitamos (solo queremos un marcador)

        //ponemos el marcador temporal azul en la ubicación señalada por el usuario
        marcadorAzul = googleMap.addMarker(new MarkerOptions().position(ubicacionTemporal).icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)).title("Nueva Ubicación"));

        //habilitamos el botón para confirmar el cambio (si no hay ubicación temporal lo queremos deshabilitado)
        btActulizarUbicacionDetail.setEnabled(true);
    }

    private void onFavClick(View v) {
        isFavorito = !isFavorito;
        //debemos cambiar tambien el favorito del objeto place actual que tenemos, porque si no lo hacemos, y guardamos cambios se producirá una inconsistencia. Esta función actualizará el favorito en la base de datos pero si guardamos cambios el objeto actual todavía tendrá la información anterior y se sobreescribirá, no realizando el cambio
        placeActual.setIsFavorito(isFavorito);
        viewModel.updateFavorite(placeActual.getId(), isFavorito); //actualizamos el icono de favorito con el isFavorito de la clase mientras mandamos en segundo plano la información a la bbdd
        actualizarIconoFav();
    }

    private void onDeleteClick(View v) {
        PlaceDeleteFragment.newInstance(placeActual).show(getSupportFragmentManager(), "delete_tag");
    }

    private  void onShowMapclick(View v){
        showMap = !showMap;
        View view = findViewById(R.id.containerMapDetail);
        if(showMap) {
            view.setVisibility(view.VISIBLE);
            btDesplegarMapa.setText(R.string.btOcultarMapa);
        }else{
            view.setVisibility(view.GONE);
            btDesplegarMapa.setText(R.string.btDesplegarMapa);
        }
    }

    private void onSaveClick(View v) {
        if (txtTituloDetail.getText().toString().isEmpty()) {
            txtTituloDetail.setError("El título es obligatorio");
            return;
        }
        placeActual.setTitulo(txtTituloDetail.getText().toString());
        placeActual.setDescripcion(txtDescripcionDetail.getText().toString());
        //no guardamos la ubicación (latitud, longitud) nueva porque si la hemos cambiado en el mapa ya está actualizada y dentro del objeto placeActual(y si no, no necesitamos actualizar esa parte)
        viewModel.updatePlace(placeActual);
        finish();
    }
    private void onUpdatePlaceLocationClick(View v) {

        if(ubicacionTemporal != null){
            placeActual.setLatitud(ubicacionTemporal.latitude);
            placeActual.setLongitud(ubicacionTemporal.longitude);

            //quitamos los marcadores, el antiguo marcador rojo y el temporal azul
            if(marcadorRojo != null) marcadorRojo.remove();
            if(marcadorAzul != null) marcadorAzul.remove();

            //ponemos el nuevo marcador rojo de la nueva ubicación seleccionada y guardada por el usuario
            marcadorRojo = googleMap.addMarker(new MarkerOptions().position(ubicacionTemporal).title(placeActual.getTitulo()));

            //movemos la camara del mapa a la nueva ubicación guardada
            googleMap.animateCamera(CameraUpdateFactory.newLatLng(ubicacionTemporal));

            //reseteamos al estado inicial
            ubicacionTemporal = null;
            btActulizarUbicacionDetail.setEnabled(false);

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


}