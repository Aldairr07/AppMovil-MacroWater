package com.example.multistoreapp1001.presentation.registerStore

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.multistoreapp1001.R
import com.example.multistoreapp1001.presentation.component.CategoryDropdown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterStoreScreen (){

    var selectedCategory by remember { mutableStateOf(value="") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text="Registro de la Tienda")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
    ) {
        paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(all = 16.dp)
                .verticalScroll(state = rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_store_register),
                contentDescription = "Registrarme mi Tienda",
                modifier = Modifier.size(60.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))

            //Nombre de la Tienda
            OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.fillMaxSize(),
                label = {Text(text="Nombre de la Tienda")},
                leadingIcon = { Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Icono Nombre de la Tienda"
                )},
                singleLine = true
            )

            Spacer(modifier=Modifier.height(12.dp))

            //Descripcion de la Tienda
            OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.fillMaxSize(),
                label = {Text(text="Descripcion de la Tienda")},
                leadingIcon = { Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Icono Descripcion de la Tienda"
                )},
                minLines = 3,
                maxLines = 4
            )

            Spacer(modifier=Modifier.height(12.dp))

            //Menu desplegable con las categorias
            CategoryDropdown(
                selectedCategory = selectedCategory,
                onCategorySelected = { category ->
                    selectedCategory = category
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {},
                modifier=Modifier.fillMaxSize()
            ){
                Row{
                    Text(text="Siguiente")
                    Spacer(modifier = Modifier.width(8.dp))

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Icono Siguiente"
                    )
                }
            }
        }
    }
}