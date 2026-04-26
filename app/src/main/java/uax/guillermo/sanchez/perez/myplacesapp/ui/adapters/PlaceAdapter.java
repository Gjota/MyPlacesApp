package uax.guillermo.sanchez.perez.myplacesapp.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import uax.guillermo.sanchez.perez.myplacesapp.R;
import uax.guillermo.sanchez.perez.myplacesapp.model.Place;
import java.util.List;

public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder> {

    //con el enum definimos las acciones que podemos hacer en nuestro listener (nos da limpieza y nos facilita introducir nuevos listeners)
    public  enum Action{
        DETAIL,
        FAVORITE,
        DELETE,
    }

    // con esta interfaz definimos las acciones que pueden ocurrir. Así cuando en el main realicemos una acción (le pasamos el controlador/listener)
    public interface OnPlaceActionListener {
        void onAction(Place place, Action action);
    }
    private List<Place> listaPlaces;
    private final OnPlaceActionListener listener; // Nuestra interfaz de eventos



    public PlaceAdapter(List<Place> listaPlaces, OnPlaceActionListener listener) {
        this.listaPlaces = listaPlaces;
        this.listener = listener;
    }

    // método para actualizar la lista de ubicaciones cuando el ViewModel cambie los datos
    public void updateplaces(List<Place> newPlaces) {
        if(newPlaces != null){
            this.listaPlaces = newPlaces ;
            notifyDataSetChanged(); // Avisa a la vista para redibujarse
        }
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // "Inflamos" el diseño XML de una sola fila (item_task.xml)
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_place, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        // Aquí unimos los datos de la Ubicación con los elementos visuales
        Place placeActual = listaPlaces.get(position);
        holder.bind(placeActual, listener);
    }

    @Override
    public int getItemCount() {
        return listaPlaces.size();
    }

    // CLASE INTERNA: Mantiene las referencias a los views de la fila
    static class PlaceViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitulo;
        ImageButton btFavMain, btDeleteMain; //esto antes eran Buttons pero al poner el icono lo tratamos como ImageButton
        View rootView; // Toda la fila

        public PlaceViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtItemTitulo);
            btFavMain = itemView.findViewById(R.id.btnItemFav);
            btDeleteMain = itemView.findViewById(R.id.btnItemDelete);
            rootView = itemView;
        }

        public void bind(Place place, OnPlaceActionListener listener) {
            txtTitulo.setText(place.getTitulo());

            //cambiamos el icono de favorito dependiendo de si es o no favorito
            int icon = place.isFavorito() ? R.drawable.ic_fav : R.drawable.ic_no_fav;
            btFavMain.setImageResource(icon);

            //aqui definimos los eventos del listener

            //este click en el rootView, que es el view donde tenemos la información de la ubicación en la lista nos vella a la vista de detalles de esa ubicación
            rootView.setOnClickListener(v -> listener.onAction(place, Action.DETAIL));

            // este click en el botón de favorito (del item de la lista de ubicaciones de la patalla frincipal/MainActivity) marca como favorito una ubicación, cambia el icono y actualiza en la bbdd
            btFavMain.setOnClickListener(v -> listener.onAction(place, Action.FAVORITE));

            // este click en el boton de borrar del item, elimina la ubicación 
            btDeleteMain.setOnClickListener(v -> listener.onAction(place, Action.DELETE));
        }
    }
}