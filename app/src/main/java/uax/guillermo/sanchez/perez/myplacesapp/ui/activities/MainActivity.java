package uax.guillermo.sanchez.perez.myplacesapp.ui.activities;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import uax.guillermo.sanchez.perez.myplacesapp.R;
import uax.guillermo.sanchez.perez.myplacesapp.model.Place;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import uax.guillermo.sanchez.perez.myplacesapp.ui.adapters.PlaceAdapter;
import uax.guillermo.sanchez.perez.myplacesapp.ui.fragments.PlaceDeleteFragment;
import uax.guillermo.sanchez.perez.myplacesapp.viewmodel.PlaceViewModel;
import uax.guillermo.sanchez.perez.myplacesapp.utils.PrefsManager;

public class MainActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "1";
    private PlaceViewModel viewModel;
    private PlaceAdapter adapter;
    private PrefsManager prefsManager;
    private ProgressBar progressBar;
    private LiveData<List<Place>> placesLiveData; //aquí guardamos la lista de ubicaciones


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //inicializamos las preferencias del usuario
        prefsManager = new PrefsManager(this);

        setContentView(R.layout.activity_main);

        createNotificationChannel();//creamos el canal de notificacion
        configurarToolbar();//Configurar la Toolbar para que aparezca el título y el menú
        configurarView();//Configuramos la lista visual de las ubicaciones y creamos el adaptador
        configurarBtCreatePlace();//configuramos el boton para crear nueva ubicacion
        configurarViewModel();//configuramos el viewmodel
        actualizarObservador();//realizamos la carga inicial respetando los filtros guardados por el usuario
    }

    public void configurarToolbar(){
        setSupportActionBar(findViewById(R.id.toolbar));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        //generamos el menu
        getMenuInflater().inflate(R.menu.menu_main, menu);

        //comprobamos las preferencias del usuario
        menu.findItem(R.id.filtrarFavs).setIcon(prefsManager.getSoloFavoritos() ? R.drawable.ic_fav_menu_selected : R.drawable.ic_no_fav);
        menu.findItem(R.id.ordenAlfabetico).setIcon(prefsManager.getOrdenarAZ() ? R.drawable.ic_order_filter_selected : R.drawable.ic_order_filter);

        return super.onCreateOptionsMenu(menu);
    }

    public void configurarView(){

        RecyclerView recyclerView = findViewById(R.id.recyclerViewPlaces);
        //inicializamos la progressbar
        progressBar = findViewById(R.id.progressBar);

        //inicializamos adaptador
            adapter = new PlaceAdapter(new ArrayList<>(),this::onPlaceAction);

        //le asignamos el adaptador al reciclerview
        recyclerView.setAdapter(adapter);

        //asignamos un layout manager
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
    }

    public void configurarViewModel(){
        //inicializamos el viewmodel
        viewModel = new ViewModelProvider(this).get(PlaceViewModel.class);
    }

    public void actualizarObservador(){

        //confirmamos si hay observador previo, si lo hay lo eliminamos para evitar que se lancen varios observadores simultaneamente
        if(placesLiveData != null){
            placesLiveData.removeObservers(this);
        }

        //miramos si hay preferencias del usuario guardadas (filtros)
        boolean filtroFavoritos = prefsManager.getSoloFavoritos();
        boolean filtroAlfabetico = prefsManager.getOrdenarAZ();

        //pedimos los datos a room segun el filtro aplicado a traves del viewmodel
        placesLiveData = viewModel.getPlaces(filtroFavoritos, filtroAlfabetico);

        //observamos los cambios que se produzcan
        placesLiveData.observe(this, places -> adapter.updateplaces(places));

    }

    //este es el manejador de eventos que le pasamos al adaptador, asi seleccionado la acción especifica (enumerada en el enum del adaptador) definimos que hacer en cada caso.
    private void onPlaceAction(Place place, PlaceAdapter.Action action){
        switch (action){
            case DETAIL:
                Intent intent = new Intent(this,DetailActivity.class);
                //intent.putExtra("PLACE_ID", place.getId());// EL FEEDBACK NOS PIDE QUE PASEMOS EN EL INTENT EL ID DE LA UBICACIÓN, PERO TENIENDO YA EL OBJETO PLACE ES MAS EFICIENTE PASAR EL PLACE SERIALIZADO Y UTILIZARLO DIRECTAMENTE, ASI NOS AHORRAMOS UNA LLAMADA A LA BBDD PARA COGER LA PLACE POR EL ID (YA LA TENEMOS)
                intent.putExtra("PLACE_DETAIL", place); //por eso lo hago asi
                startActivity(intent);
                break;
            case FAVORITE:
                viewModel.updateFavorite(place.getId(), !place.isFavorito());
                //Aqui podríamos actualizar tambien el icono de favorito, pero como al actualizarse el favorito se va a pintar en 16ms porque el live data esta observando, no es necesario
                break;
            case DELETE:
                //llamamos al fragmento para borrar la ubicación (que tiene introducida la logica de borrado)
                PlaceDeleteFragment.newInstance(place).show(getSupportFragmentManager(), "delete_tag");
                break;

        }
    }

    public void configurarBtCreatePlace(){
        findViewById(R.id.btCreatePlace).setOnClickListener(v -> {
            Intent intent = new Intent(this, CreatePlaceActivity.class);
            startActivity(intent); // No necesitamos launcher si CreateActivity guarda directamente en DB (con el LiveData no es necesario)
        });
    }

    //para el menu

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        //manejamos el boton del menu seleccionado
        if (id == R.id.filtrarFavs) return manejarFiltroFavoritos(item);
        if (id == R.id.ordenAlfabetico) return manejarFiltroAlfabetico(item);
        if (id == R.id.cargarUbicaciones){
            cargarDatosMock();
            return true;
        }
        if (id == R.id.lanzarNotificacion) {
            showNotification();
            return true;
        }
        if (id == R.id.ultimaActualizacion) {
            showUltimaActualizacio();
            return true;
        }
        return super.onOptionsItemSelected(item);

    }

    //para la notificación
    private void createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is not in the Support Library.(documentación android developers)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "name", importance);

            //registramos el canal de notificaciones en el sismtema
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void showNotification() {

        //comprobamos que tenemos permiso para enviar notificaciones al usuario, y si no, lo pedimos
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){//esto es porque solo es necesairo pedir permiso en versiones superiores
            if(ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED){//si no tenemos permiso

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},101);
                return; //para que no intente lanzar la notificación sin permiso
            }
        }

        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(getString(R.string.tituloNotificacion))
                .setContentText(getString(R.string.cuerpoNotificacion))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);


        NotificationManagerCompat.from(this).notify(1, builder.build());
    }

    //para la simulación de los datos mock
    private void cargarDatosMock(){



        //hacemos visible la progressbar
        progressBar.setVisibility(View.VISIBLE);

        //creamos un executor service y un handler para simular  la carga de datos
        ExecutorService executor= Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() ->{

            try {
                //dormimos el hilo 2 segundos
                Thread.sleep(2000);

                List<Place> datosMock = new ArrayList<>();
                datosMock.add(new Place("mock1","descripción mock1", false, 48.8584, -4.1184));
                datosMock.add(new Place("mock2","descripción mock2", true, 48.8584, -4.1184));
                datosMock.add(new Place("mock3","descripción mock3", false, 48.8584, -4.1184));
                datosMock.add(new Place("mock4","descripción mock4", true, 48.8584, -4.1184));
                datosMock.add(new Place("mock5","descripción mock5", false, 48.8584, -4.1184));

                //introducimos los datos
                for (Place placeMock : datosMock) {
                    viewModel.addPlace(placeMock);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            //ahora con el handler manejamos el post
            handler.post(() ->{
                //ocultamos el progressbar
                progressBar.setVisibility(View.GONE);
                //mandamos mensaje de exito al usuario
                Toast.makeText(this, R.string.cargaDatosMock,Toast.LENGTH_SHORT).show();
            });
        });
    }

    //al ejecutar estos metodos lanzamos actualizarObservador() para obtener y observar los datos correspondientes

    //para el manejo del filtro de favoritos del menu
    private boolean manejarFiltroFavoritos(MenuItem item){
        boolean nuevoEstado = !prefsManager.getSoloFavoritos();
        prefsManager.setSoloFavoritos(nuevoEstado);
        item.setIcon(nuevoEstado ? R.drawable.ic_fav_menu_selected : R.drawable.ic_no_fav);
        actualizarObservador();
        return true;
    }

    //para el manejo del filtro de orden alfabetico del menu

    private boolean manejarFiltroAlfabetico(MenuItem item){
        boolean nuevoEstadoAZ = !prefsManager.getOrdenarAZ();
        prefsManager.setOrdenarAZ(nuevoEstadoAZ);
        item.setIcon(nuevoEstadoAZ ? R.drawable.ic_order_filter_selected : R.drawable.ic_order_filter);
        actualizarObservador();
        return true;
    }

    private void showUltimaActualizacio(){
        //aqui realizamos el manejo del formato de fecha y hora en relación al sistema (EN/ES)
        Date date = new Date();

        //con esto accedemos al formato del sistema
        DateFormat dateFormat = android.text.format.DateFormat.getDateFormat(this);
        DateFormat timeFormat = android.text.format.DateFormat.getTimeFormat(this);

        String fechaFormateada = dateFormat.format(date);
        String horaFormateada = timeFormat.format(date);

        String fechaUltimaActualizacion = getString(R.string.ultimaActualizacion) + ": "
                + fechaFormateada + " " + horaFormateada;

        //mostramos el mensaje con la fecha formateada por la configuración del sistema
        Toast.makeText(this, fechaUltimaActualizacion,Toast.LENGTH_SHORT).show();
    }


}