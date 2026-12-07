package com.example.vente_tu_inmueble;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.material.textfield.TextInputEditText;

/**
 * Pantalla de inicio de sesión. Valida campos y credenciales contra
 * los datos guardados durante el registro.
 */
public class InicioSesionFragment extends Fragment {

    private TextInputEditText editEmail;
    private TextInputEditText editPassword;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vista, savedInstanceState);

        editEmail = vista.findViewById(R.id.editLoginEmail);
        editPassword = vista.findViewById(R.id.editLoginPassword);

        vista.findViewById(R.id.btnIniciarSesion).setOnClickListener(v -> iniciarSesion(vista));
        vista.findViewById(R.id.textIrARegistro).setOnClickListener(v ->
                Navigation.findNavController(vista)
                        .navigate(R.id.action_inicioSesionFragment_to_registroFragment));
    }

    private void iniciarSesion(View vista) {
        String email = textoDe(editEmail);
        String password = textoDe(editPassword);

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(requireContext(), R.string.msg_campos_vacios, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(requireContext(), R.string.msg_email_invalido, Toast.LENGTH_SHORT).show();
            return;
        }

        UsuarioRepositorio usuarioRepositorio = new UsuarioRepositorio(requireContext());

        if (!usuarioRepositorio.existeUsuarioRegistrado()) {
            Toast.makeText(requireContext(), R.string.msg_no_hay_usuario, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!usuarioRepositorio.validarCredenciales(email, password)) {
            Toast.makeText(requireContext(), R.string.msg_credenciales_invalidas, Toast.LENGTH_SHORT).show();
            return;
        }

        Navigation.findNavController(vista)
                .navigate(R.id.action_inicioSesionFragment_to_inicioFragment);
    }

    private String textoDe(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }
}
