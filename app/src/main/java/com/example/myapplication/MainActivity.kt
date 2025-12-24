package com.example.myapplication

import android.content.ContentValues
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.shape.RoundedCornerShape




// ================= DATA CLASS =================
data class User(val id: Int, val name: String, val age: Int, val gender: String)

// ================= MAIN ACTIVITY =================
class MainActivity : ComponentActivity() {

    private val dbHelper by lazy { DatabaseHelper(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                var showSplash by remember { mutableStateOf(true) }

                if (showSplash) {
                    SplashScreen {
                        showSplash = false
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        UserListScreen(dbHelper)
                    }
                }
            }
        }
    }
}

// ================= DATABASE FUNCTIONS =================
private fun addUserToDatabase(dbHelper: DatabaseHelper, name: String, age: Int, gender: String) {
    if (name.isBlank() || gender.isBlank() || age <= 0) return

    val db = dbHelper.writableDatabase
    val values = ContentValues().apply {
        put(DatabaseHelper.NAME, name)
        put(DatabaseHelper.AGE, age)
        put(DatabaseHelper.GENDER, gender)
    }
    db.insert(DatabaseHelper.TABLE_NAME, null, values)
    db.close()
}

private fun getUsersFromDatabase(dbHelper: DatabaseHelper): List<User> {
    val list = mutableListOf<User>()
    val db = dbHelper.readableDatabase
    val cursor = db.query(
        DatabaseHelper.TABLE_NAME,
        null,
        null,
        null,
        null,
        null,
        "${DatabaseHelper.ID} DESC"
    )

    while (cursor.moveToNext()) {
        list.add(
            User(
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.NAME)),
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.AGE)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.GENDER))
            )
        )
    }

    cursor.close()
    db.close()
    return list
}

private fun deleteUserFromDatabase(dbHelper: DatabaseHelper, userId: Int) {
    val db = dbHelper.writableDatabase
    db.delete(DatabaseHelper.TABLE_NAME, "${DatabaseHelper.ID} = ?", arrayOf(userId.toString()))
    db.close()
}

private fun updateUserInDatabase(dbHelper: DatabaseHelper, user: User) {
    val db = dbHelper.writableDatabase
    val values = ContentValues().apply {
        put(DatabaseHelper.NAME, user.name)
        put(DatabaseHelper.AGE, user.age)
        put(DatabaseHelper.GENDER, user.gender)
    }
    db.update(
        DatabaseHelper.TABLE_NAME,
        values,
        "${DatabaseHelper.ID} = ?",
        arrayOf(user.id.toString())
    )
    db.close()
}

// ================= SPLASH SCREEN =================
@Composable
fun SplashScreen(onFinish: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onFinish()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.primary
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier.size(140.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "SQLite",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

// ================= MAIN SCREEN =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListScreen(dbHelper: DatabaseHelper) {
    var users by remember { mutableStateOf(listOf<User>()) }
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val genderOptions = listOf("Laki-laki", "Perempuan")
    var userToEdit by remember { mutableStateOf<User?>(null) }
    var userToDelete by remember { mutableStateOf<User?>(null) }


    val refresh = { users = getUsersFromDatabase(dbHelper) }
    LaunchedEffect(Unit) { refresh() }

    userToEdit?.let {
        EditUserDialog(
            user = it,
            onDismiss = { userToEdit = null },
            onConfirm = { updated ->
                updateUserInDatabase(dbHelper, updated)
                refresh()
                userToEdit = null
            }
        )
    }
    userToDelete?.let { user ->
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("Konfirmasi") },
            text = { Text("Apakah yakin ingin menghapus?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    onClick = {
                        deleteUserFromDatabase(dbHelper, user.id)
                        refresh()
                        userToDelete = null
                    }
                ) {
                    Text("Ya", color = MaterialTheme.colorScheme.onError)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { userToDelete = null }
                ) {
                    Text("Tidak")
                }
            }
        )
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("Tambah Pengguna", style = MaterialTheme.typography.headlineSmall)

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nama") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text("Umur") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // ===== DROPDOWN JENIS KELAMIN =====
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = gender,
                onValueChange = {},
                readOnly = true,
                label = { Text("Jenis Kelamin") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                genderOptions.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            gender = it
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            modifier = Modifier.align(Alignment.End),
            onClick = {
                addUserToDatabase(dbHelper, name, age.toIntOrNull() ?: 0, gender)
                name = ""; age = ""; gender = ""
                refresh()
            }
        ) {
            Text("Simpan")
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        )
        {
        items(users, key = { it.id }) { user ->
                UserItem(
                    user,
                    onEdit = { userToEdit = user },
                    onDelete = {
                        userToDelete = user
                    }
                )
            }
        }
    }
}

// ================= ITEM & DIALOG =================
@Composable
fun UserItem(
    user: User,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Umur: ${user.age} tahun",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Jenis Kelamin: ${user.gender}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditUserDialog(
    user: User,
    onDismiss: () -> Unit,
    onConfirm: (User) -> Unit
) {
    var name by remember { mutableStateOf(user.name) }
    var age by remember { mutableStateOf(user.age.toString()) }
    var gender by remember { mutableStateOf(user.gender) }
    var expanded by remember { mutableStateOf(false) }

    val genderOptions = listOf("Laki-laki", "Perempuan")

    AnimatedVisibility(
        visible = true,
        enter = scaleIn() + fadeIn(),
        exit = scaleOut() + fadeOut()
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Edit Pengguna") },
            text = {
                Column {
                    OutlinedTextField(name, { name = it }, label = { Text("Nama") })
                    OutlinedTextField(age, { age = it }, label = { Text("Umur") })

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = gender,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Jenis Kelamin") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                            },
                            modifier = Modifier.menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            genderOptions.forEach {
                                DropdownMenuItem(
                                    text = { Text(it) },
                                    onClick = {
                                        gender = it
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onConfirm(
                        user.copy(
                            name = name,
                            age = age.toIntOrNull() ?: user.age,
                            gender = gender
                        )
                    )
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismiss) {
                    Text("Batal")
                }
            }
        )
    }
}




