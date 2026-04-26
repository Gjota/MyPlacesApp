package uax.guillermo.sanchez.perez.myplacesapp.ui.fragments;

import android.app.AlertDialog;
import android.app.Dialog;
import androidx.fragment.app.DialogFragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.lifecycle.ViewModelProvider;

import uax.guillermo.sanchez.perez.myplacesapp.R;
import uax.guillermo.sanchez.perez.myplacesapp.model.Place;
import uax.guillermo.sanchez.perez.myplacesapp.ui.activities.MainActivity;
import uax.guillermo.sanchez.perez.myplacesapp.viewmodel.PlaceViewModel;

public class PlaceDeleteFragment extends DialogFragment {

    private static final String ARG_PLACE = "place_argument";

    private Place place;
    private PlaceViewModel viewModel;


    public static PlaceDeleteFragment newInstance(Place place){
        PlaceDeleteFragment deleteFragment = new PlaceDeleteFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PLACE, place);
        deleteFragment.setArguments(args);
        return deleteFragment;
    }

    public Dialog onCreateDialog(Bundle savedInstanceState){

        //recuperamos los datos de la ubicacion
        if(getArguments() != null){
            place = (Place) getArguments().getSerializable(ARG_PLACE);
        }

        //conectamos con el view model de la activity (que puede ser de la main o de la detail)
        viewModel = new ViewModelProvider(requireActivity()).get(PlaceViewModel.class);

        //inflamos el fragment
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.fragment_delete_place, null);

        //configuramos los botones y textos
        TextView txtMensaje = view.findViewById(R.id.txtFragmentDelete);
        Button btCancel = view.findViewById(R.id.btFragmentCancel);
        Button btDelete = view.findViewById(R.id.btFragmentDelete);

        //personalizamos el texto con el nombre de la ubicacion que queremos borrar
        txtMensaje.append(" " + place.getTitulo() + "?");

        //establecemos los listeners
        btCancel.setOnClickListener(v -> dismiss());//esto cierra el fragmento
        btDelete.setOnClickListener(v-> {
            viewModel.deletePlace(place);//borramos la ubicación

            //si estamos en detail tenemos que finalizar la actividad y volver al main
            if(getActivity() != null && !(getActivity() instanceof MainActivity)) {
                getActivity().finish();
            }
            dismiss();
        });

        //construimos el fragmento y lo devolvemos
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setView(view);
        return builder.create();
    }


}
