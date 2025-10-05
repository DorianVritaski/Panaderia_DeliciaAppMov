package com.example.appdelicia01.ui.catalog;

import android.content.Intent;
// SharedPreferences ya no es necesaria para la lógica de sesión aquí
// import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdelicia01.R;
import com.example.appdelicia01.data.SampleData;
import com.example.appdelicia01.domain.model.Product;
import com.example.appdelicia01.ui.auth.LoginActivity;
import com.example.appdelicia01.ui.cart.CartActivity;
import com.example.appdelicia01.ui.cart.CartManager;
import com.example.appdelicia01.ui.profile.ProfileActivity;
// Importar FirebaseAuth y FirebaseUser
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class CatalogActivity extends AppCompatActivity {
    private ProductAdapter adapter;
    private FloatingActionButton fabCart;
    private FirebaseAuth mAuth; // Instancia de FirebaseAuth

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_catalog);

        // Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbarCatalog);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Catálogo");
        }

        List<Product> items = SampleData.products();
        RecyclerView rv = findViewById(R.id.rvProducts);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ProductAdapter(items, new ProductAdapter.Listener() {
            @Override
            public void onAdd(Product p, int quantity) {
                CartManager.getInstance().addToCart(p, quantity);
                Toast.makeText(CatalogActivity.this,
                        p.getName() + " x" + quantity + " agregado al carrito",
                        Toast.LENGTH_SHORT).show();
                Log.d("CatalogActivity", "Product added in onAdd, calling updateCartBadge().");
                updateCartBadge();
            }

            @Override
            public void onShare(Product p) {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT, p.getName() + " – S/ " + p.getPrice());
                startActivity(Intent.createChooser(share, "Compartir producto"));
            }
        });

        fabCart = findViewById(R.id.fabCart);
        fabCart.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, CartActivity.class);
            startActivity(intent);
        });

        rv.setAdapter(adapter);

        findViewById(android.R.id.content).setOnLongClickListener(v -> {
            startActivity(new Intent(CatalogActivity.this, CartActivity.class));
            return true;
        });

        updateCartBadge();
    }

    private void updateCartBadge() {
        if (fabCart == null) {
            Log.e("CatalogActivity", "FAB IS NULL in updateCartBadge! Cannot update badge.");
            return;
        }
        int itemCount = CartManager.getInstance().getTotalItemCount();
        Log.d("CatalogActivity", "updateCartBadge - Item count: " + itemCount);
        if (itemCount > 0) {
            fabCart.show();
        } else {
            fabCart.hide();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main_menu, menu);
        // Podrías opcionalmente cambiar el texto del ítem de perfil aquí
        // basado en si el usuario está logueado o no, o añadir un ítem de "Logout".
        // Por ejemplo:
        // MenuItem profileItem = menu.findItem(R.id.action_profile);
        // FirebaseUser currentUser = mAuth.getCurrentUser();
        // if (currentUser != null) {
        //     profileItem.setTitle("Ver Perfil (" + currentUser.getEmail() + ")");
        //     // Considera añadir un ítem de Logout dinámicamente o tener uno siempre visible
        //     // menu.add(Menu.NONE, R.id.action_logout, Menu.NONE, "Cerrar Sesión");
        // } else {
        //     profileItem.setTitle("Iniciar Sesión / Perfil");
        // }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.action_profile) {
            navigateToProfile();
            return true;
        } else if (itemId == R.id.action_view_cart) {
            navigateToCart();
            return true;
        }
        // else if (itemId == R.id.action_logout) { // Si añades un ítem de logout
        //     mAuth.signOut();
        //     Toast.makeText(this, "Sesión cerrada.", Toast.LENGTH_SHORT).show();
        //     // Opcional: Podrías querer reiniciar esta actividad o ir a LoginActivity
        //     // Intent intent = new Intent(CatalogActivity.this, LoginActivity.class);
        //     // intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        //     // startActivity(intent);
        //     // finish();
        //     invalidateOptionsMenu(); // Para actualizar el menú si cambiaste títulos
        //     return true;
        // }

        return super.onOptionsItemSelected(item);
    }

    private void navigateToProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // Usuario está logueado, ir a ProfileActivity
            Log.d("CatalogActivity", "Usuario logueado ("+ currentUser.getEmail() +"). Navegando a ProfileActivity.");
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        } else {
            // Usuario no está logueado, ir a LoginActivity
            Log.d("CatalogActivity", "Usuario no logueado. Navegando a LoginActivity.");
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            Toast.makeText(this, "Por favor, inicia sesión para ver tu perfil.", Toast.LENGTH_LONG).show();
        }
    }

    private void navigateToCart() {
        Intent intent = new Intent(this, CartActivity.class);
        startActivity(intent);
    }
}
