package com.pjsoft.fakestoreapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.foundation.clickable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.pjsoft.fakestoreapp.components.ErrorState
import com.pjsoft.fakestoreapp.components.LoadingState
import com.pjsoft.fakestoreapp.models.Product
import com.pjsoft.fakestoreapp.services.ProductService
import com.pjsoft.fakestoreapp.ui.theme.DarkText
import com.pjsoft.fakestoreapp.ui.theme.LimeBackground
import com.pjsoft.fakestoreapp.ui.theme.White
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Composable
fun ProductDetailScreen(navController: NavController, productId: Int) {
    var product by remember { mutableStateOf<Product?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(true) {
        scope.launch {
            try {
                val retrofit = Retrofit.Builder()
                    .baseUrl("https://fakestoreapi.com/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                val service = retrofit.create(ProductService::class.java)
                val result = async(Dispatchers.IO) { service.getProductById(productId) }
                product = result.await()
                loading = false
            } catch (e: Exception) {
                loading = false
                error = true
            }
        }
    }

    when {
        loading -> LoadingState()
        error -> ErrorState { loading = true; error = false }
        else -> product?.let { ProductDetailContent(it) }
    }
}

@Composable
fun ProductDetailContent(product: Product) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LimeBackground)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        AsyncImage(
            model = product.image,
            contentDescription = product.title,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(25.dp))
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = product.title,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = DarkText
        )
        Text(
            text = "$${product.price}",
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = product.description,
            fontSize = 14.sp,
            color = DarkText.copy(alpha = 0.7f),
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Choose Size",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = DarkText
        )
        Spacer(modifier = Modifier.height(10.dp))
        var selectedSize by remember { mutableStateOf("M") }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("XS", "S", "M", "L", "XL").forEach { size ->
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (selectedSize == size) Color(0xFFE4EE4D) else White)
                        .border(
                            width = 1.dp,
                            color = if (selectedSize == size) Color(0xFF000000) else Color.LightGray,
                            shape = CircleShape
                        )
                        .clickable { selectedSize = size },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = size,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedSize == size) DarkText else Color.Gray
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(28.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                modifier = Modifier
                    .weight(1f)
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Add to Cart",
                    color = DarkText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = DarkText),
                modifier = Modifier
                    .weight(1f)
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Buy Now",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}