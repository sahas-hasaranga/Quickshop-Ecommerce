package com.quickshop.ecommerce.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.Product;
import com.quickshop.ecommerce.utils.ProductRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AddProductActivity extends AppCompatActivity {

    private EditText editNewProdName;
    private Spinner spinnerCategory;
    private EditText editNewProdPrice;
    private EditText editNewProdOldPrice;
    private EditText editNewProdSizes;
    private EditText editNewProdColors;
    private EditText editNewProdDescription;
    private Button btnPublishProduct;

    private final String[] categoryNames = {"Electronics", "Fashion", "Footwear", "Groceries", "Beauty", "Home Living"};
    private final String[] categoryIds = {"electronics", "fashion", "footwear", "grocery", "beauty", "home"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        ImageView btnAddProductBack = findViewById(R.id.btnAddProductBack);
        editNewProdName = findViewById(R.id.editNewProdName);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        editNewProdPrice = findViewById(R.id.editNewProdPrice);
        editNewProdOldPrice = findViewById(R.id.editNewProdOldPrice);
        editNewProdSizes = findViewById(R.id.editNewProdSizes);
        editNewProdColors = findViewById(R.id.editNewProdColors);
        editNewProdDescription = findViewById(R.id.editNewProdDescription);
        btnPublishProduct = findViewById(R.id.btnPublishProduct);

        btnAddProductBack.setOnClickListener(v -> finish());

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categoryNames);
        spinnerCategory.setAdapter(spinnerAdapter);

        btnPublishProduct.setOnClickListener(v -> handlePublishProduct());
    }

    private void handlePublishProduct() {
        String name = editNewProdName.getText().toString().trim();
        String priceStr = editNewProdPrice.getText().toString().trim();
        String oldPriceStr = editNewProdOldPrice.getText().toString().trim();
        String desc = editNewProdDescription.getText().toString().trim();
        String sizesStr = editNewProdSizes.getText().toString().trim();
        String colorsStr = editNewProdColors.getText().toString().trim();

        if (name.isEmpty()) {
            editNewProdName.setError("Product name is required");
            return;
        }

        if (priceStr.isEmpty()) {
            editNewProdPrice.setError("Price is required");
            return;
        }

        double price;
        double oldPrice;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) {
                editNewProdPrice.setError("Price must be greater than 0");
                return;
            }
            oldPrice = oldPriceStr.isEmpty() ? price : Double.parseDouble(oldPriceStr);
        } catch (NumberFormatException e) {
            editNewProdPrice.setError("Enter a valid numeric price");
            return;
        }

        int selectedIndex = spinnerCategory.getSelectedItemPosition();
        String catId = categoryIds[selectedIndex];

        List<String> sizes = new ArrayList<>();
        if (!sizesStr.isEmpty()) {
            for (String s : sizesStr.split(",")) {
                sizes.add(s.trim());
            }
        } else {
            sizes.add("Standard");
        }

        List<String> colors = new ArrayList<>();
        if (!colorsStr.isEmpty()) {
            for (String c : colorsStr.split(",")) {
                colors.add(c.trim());
            }
        } else {
            colors.add("Default");
        }

        int drawableRes;
        String defaultPhotoUrl;
        if (catId.equals("electronics")) { drawableRes = R.drawable.img_prod_headphones; defaultPhotoUrl = "http://127.0.0.1:3000/images/p1.jpg"; }
        else if (catId.equals("footwear")) { drawableRes = R.drawable.img_prod_shoes; defaultPhotoUrl = "http://127.0.0.1:3000/images/p5.jpg"; }
        else if (catId.equals("grocery")) { drawableRes = R.drawable.img_prod_coffee; defaultPhotoUrl = "http://127.0.0.1:3000/images/p11.jpg"; }
        else if (catId.equals("beauty")) { drawableRes = R.drawable.img_prod_perfume; defaultPhotoUrl = "http://127.0.0.1:3000/images/p13.jpg"; }
        else if (catId.equals("fashion")) { drawableRes = R.drawable.img_prod_backpack; defaultPhotoUrl = "http://127.0.0.1:3000/images/p8.jpg"; }
        else { drawableRes = R.drawable.img_prod_tshirt; defaultPhotoUrl = "http://127.0.0.1:3000/images/p15.jpg"; }

        String id = "prod_" + System.currentTimeMillis();
        Product newProduct = new Product(
                id,
                name,
                catId,
                price,
                oldPrice,
                5.0f,
                1,
                desc.isEmpty() ? "Brand new item in high quality." : desc,
                drawableRes,
                true,
                sizes,
                colors
        );
        newProduct.setImageUrl(defaultPhotoUrl);

        ProductRepository.getInstance().addProduct(newProduct);
        Toast.makeText(this, "Product published successfully! 🚀", Toast.LENGTH_LONG).show();
        finish();
    }
}
