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
 * Registro de usuario con validaciones de nombre, formato de email y
 * longitud mínima de contraseña.
 */
public class RegistroFragment extends Fragment {

    private TextInputEditText editNombre;
    private TextInputEditText editEmail;
    private TextInputEditText editPassword;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vista, savedInstanceState);

        editNombre = vista.findViewById(R.id.editRegistroNombre);
        editEmail = vista.findViewById(R.id.editRegistroEmail);
        editPassword = vista.findViewById(R.id.editRegistroPassword);

        vista.findViewById(R.id.btnRegistrar).setOnClickListener(v -> registrar(vista));
        vista.findViewById(R.id.textIrALogin).setOnClickListener(v ->
                Navigation.findNavController(vista)
                        .navigate(R.id.action_registroFragment_to_inicioSesionFragment));
    }

    private void registrar(View vista) {
        String nombre = textoDe(editNombre);
        String email = textoDe(editEmail);
        String password = textoDe(editPassword);

        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(requireContext(), R.string.msg_campos_vacios, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(requireContext(), R.string.msg_email_invalido, Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(requireContext(), R.string.msg_password_corta, Toast.LENGTH_SHORT).show();
            return;
        }

        new UsuarioRepositorio(requireContext()).registrarUsuario(nombre, email, password);
        Toast.makeText(requireContext(), R.string.msg_registro_exitoso, Toast.LENGTH_SHORT).show();

        Navigation.findNavController(vista)
                .navigate(R.id.action_registroFragment_to_inicioSesionFragment);
    }

    private String textoDe(TextInputEditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }
}
