package com.quickshop.ecommerce.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.CartItem;
import com.quickshop.ecommerce.models.Order;
import com.quickshop.ecommerce.utils.CartManager;
import com.quickshop.ecommerce.utils.OrderManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    private CartManager cartManager;
    private OrderManager orderManager;

    private ImageView btnCheckoutBack;
    private EditText editCustomerName;
    private EditText editCustomerPhone;
    private EditText editCustomerAddress;
    private EditText editCustomerCity;
    private EditText editCustomerPostal;

    private RadioGroup rgDeliverySpeed;
    private RadioButton rbStandardDelivery;
    private RadioButton rbExpressDelivery;

    private RadioGroup rgPaymentMethod;
    private RadioButton rbCOD;
    private RadioButton rbBankTransfer;
    private View cardBankTransferDetails;
    private EditText editBankReference;

    private TextView txtCheckoutSubtotal;
    private TextView txtCheckoutDelivery;
    private LinearLayout rowCheckoutDiscount;
    private TextView txtCheckoutDiscount;
    private TextView txtCheckoutTotal;

    private Button btnPlaceOrder;
    private double deliveryFee = 450.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        cartManager = CartManager.getInstance(this);
        orderManager = OrderManager.getInstance(this);

        initViews();
        setupDeliveryRadio();
        updatePriceSummary();
    }

    private void initViews() {
        btnCheckoutBack = findViewById(R.id.btnCheckoutBack);
        editCustomerName = findViewById(R.id.editCustomerName);
        editCustomerPhone = findViewById(R.id.editCustomerPhone);
        editCustomerAddress = findViewById(R.id.editCustomerAddress);
        editCustomerCity = findViewById(R.id.editCustomerCity);
        editCustomerPostal = findViewById(R.id.editCustomerPostal);

        rgDeliverySpeed = findViewById(R.id.rgDeliverySpeed);
        rbStandardDelivery = findViewById(R.id.rbStandardDelivery);
        rbExpressDelivery = findViewById(R.id.rbExpressDelivery);

        rgPaymentMethod = findViewById(R.id.rgPaymentMethod);
        rbCOD = findViewById(R.id.rbCOD);
        rbBankTransfer = findViewById(R.id.rbBankTransfer);
        cardBankTransferDetails = findViewById(R.id.cardBankTransferDetails);
        editBankReference = findViewById(R.id.editBankReference);

        rgPaymentMethod.setOnCheckedChangeListener((group, checkedId) -> {
            cardBankTransferDetails.setVisibility(
                    checkedId == R.id.rbBankTransfer ? View.VISIBLE : View.GONE
            );
        });

        txtCheckoutSubtotal = findViewById(R.id.txtCheckoutSubtotal);
        txtCheckoutDelivery = findViewById(R.id.txtCheckoutDelivery);
        rowCheckoutDiscount = findViewById(R.id.rowCheckoutDiscount);
        txtCheckoutDiscount = findViewById(R.id.txtCheckoutDiscount);
        txtCheckoutTotal = findViewById(R.id.txtCheckoutTotal);

        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);

        com.quickshop.ecommerce.models.User user = com.quickshop.ecommerce.utils.UserManager.getInstance(this).getCurrentUser();
        if (user != null) {
            editCustomerName.setText(user.getName());
            editCustomerPhone.setText(user.getPhone());
            editCustomerAddress.setText(user.getAddress());
            editCustomerCity.setText(user.getCity());
        }

        btnCheckoutBack.setOnClickListener(v -> finish());
        btnPlaceOrder.setOnClickListener(v -> handlePlaceOrder());
    }

    private void setupDeliveryRadio() {
        rgDeliverySpeed.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbExpressDelivery) {
                deliveryFee = 850.0;
            } else {
                deliveryFee = 450.0;
            }
            updatePriceSummary();
        });
    }

    private void updatePriceSummary() {
        double subtotal = cartManager.getSubtotal();
        double discount = cartManager.getDiscount();
        double total = Math.max(0, subtotal - discount + deliveryFee);

        txtCheckoutSubtotal.setText(String.format(Locale.US, "Rs. %,.0f", subtotal));
        txtCheckoutDelivery.setText(String.format(Locale.US, "Rs. %,.0f", deliveryFee));

        if (discount > 0) {
            rowCheckoutDiscount.setVisibility(View.VISIBLE);
            txtCheckoutDiscount.setText(String.format(Locale.US, "- Rs. %,.0f", discount));
        } else {
            rowCheckoutDiscount.setVisibility(View.GONE);
        }

        txtCheckoutTotal.setText(String.format(Locale.US, "Rs. %,.0f", total));
        btnPlaceOrder.setText(String.format(Locale.US, "Place Order (Rs. %,.0f)", total));
    }

    private void handlePlaceOrder() {
        String name = editCustomerName.getText().toString().trim();
        String phone = editCustomerPhone.getText().toString().trim();
        String address = editCustomerAddress.getText().toString().trim();
        String city = editCustomerCity.getText().toString().trim();

        if (name.isEmpty()) {
            editCustomerName.setError("Name is required");
            editCustomerName.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            editCustomerPhone.setError("Phone number is required");
            editCustomerPhone.requestFocus();
            return;
        }

        if (address.isEmpty()) {
            editCustomerAddress.setError("Address is required");
            editCustomerAddress.requestFocus();
            return;
        }

        if (city.isEmpty()) {
            editCustomerCity.setError("City is required");
            editCustomerCity.requestFocus();
            return;
        }

        List<CartItem> items = cartManager.getCartItems();
        if (items.isEmpty()) {
            Toast.makeText(this, "No items in cart", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String postal = editCustomerPostal.getText().toString().trim();
        String fullCity = postal.isEmpty() ? city : (city + " (" + postal + ")");

        String paymentMethod = "Cash on Delivery";
        if (rbBankTransfer.isChecked()) {
            String ref = editBankReference.getText().toString().trim();
            if (ref.isEmpty()) {
                editBankReference.setError("Enter bank transfer reference number");
                editBankReference.requestFocus();
                return;
            }
            paymentMethod = "Bank Transfer (Ref: " + ref + ")";
        }

        String orderId = "ORD-" + (int)(Math.random() * 90000 + 10000);
        String date = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());

        double subtotal = cartManager.getSubtotal();
        double discount = cartManager.getDiscount();
        double total = Math.max(0, subtotal - discount + deliveryFee);

        Order newOrder = new Order(
                orderId,
                date,
                name,
                phone,
                address,
                fullCity,
                items,
                subtotal,
                discount,
                deliveryFee,
                total,
                paymentMethod,
                "Processing"
        );
        com.quickshop.ecommerce.models.User currentUser = com.quickshop.ecommerce.utils.UserManager.getInstance(this).getCurrentUser();
        if (currentUser != null && currentUser.getId() != null) {
            newOrder.setUserId(currentUser.getId());
        }

        orderManager.addOrder(newOrder);
        com.quickshop.ecommerce.utils.AppNotificationManager.getInstance(this).addNotification(
                "Order Confirmed (#" + orderId + ")",
                String.format(Locale.US, "Your order of Rs. %,.0f (%s) is now Processing.", total, paymentMethod),
                "order",
                orderId
        );
        cartManager.clearCart();

        Intent intent = new Intent(CheckoutActivity.this, OrderSuccessActivity.class);
        intent.putExtra("orderId", orderId);
        intent.putExtra("totalAmount", total);
        startActivity(intent);
        finish();
    }
}
