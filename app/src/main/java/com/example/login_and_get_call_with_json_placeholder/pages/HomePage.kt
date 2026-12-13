package com.example.login_and_get_call_with_json_placeholder.pages

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.login_and_get_call_with_json_placeholder.models.Posts
import com.example.login_and_get_call_with_json_placeholder.viewModels.HomeViewModel
import com.example.login_and_get_call_with_json_placeholder.viewModels.PostUiState
import java.nio.file.WatchEvent


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    email: String,
    logOutClick: () -> Unit,
    homeViewModel: HomeViewModel = viewModel(),
    showContacts:()-> Unit
) {

    val uiState by homeViewModel.uiState.collectAsState()
    var search by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    var selectedPost by remember {
        mutableStateOf<Posts?>(null)
    }

    BackHandler(
        enabled = selectedPost != null
    ) {
        selectedPost = null
    }


    selectedPost?.let { post ->
        PostDetails(post = post, onBackClick = {
            selectedPost = null
        })

        // these return will get back clean the scaffold layer
        return
    }

    var isSubmitting by remember {
        mutableStateOf(false)
    }

    var showDialog by remember {
        mutableStateOf(false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
//                    Text(
//                        text = "Posts",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.Bold
//                    )
                }, actions = {
                    TextButton(
                        onClick = {
                          showContacts()
                        }, modifier = Modifier
                            .height(height = 48.dp)
                    ) {
                        Text(
                            text = "Contacts",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = ""
                        )
                    }
                    TextButton(
                        onClick = logOutClick, modifier = Modifier
                            .height(height = 48.dp)
                    ) {
                        Text(
                            text = "Logout",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Default.ExitToApp,
                            contentDescription = ""
                        )
                    }

                })
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    showDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                value = search, onValueChange = {
                    search = it
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    IconButton(onClick = {
                        homeViewModel.search(search)
                        focusManager.clearFocus()
                    }, modifier = Modifier.height(52.dp)) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "")
                    }
                },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = {
                            search = ""
                            focusManager.clearFocus()
                            homeViewModel.fetchPosts()
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "")
                        }
                    }
                }
            )
            Box(modifier = Modifier.fillMaxSize()) {
                when (val state = uiState) {
                    is PostUiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                            )
                        }
                    }

                    is PostUiState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = state.message)
                            Spacer(modifier = Modifier.height(height = 10.dp))
                            Button(onClick = { homeViewModel.fetchPosts() }) {
                                Text(text = "Retry")
                            }
                        }
                    }

                    is PostUiState.Success -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.posts) { post ->
                                // PostCard(post = post)
                                PostListItem(post = post, onClick = {
                                    selectedPost = post
                                }.also { println("Post Is ${post.id}") })
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            CreatePostAlertDialog(isSubmitting = isSubmitting, onDismissClick = {
                if (!isSubmitting) {
                    showDialog = false
                }
            }, onSubmitClick = { title, body ->
                isSubmitting = true
                homeViewModel.createNewPost(title = title, body = body, onSuccess = {
                    isSubmitting = false
                    showDialog = false
                })
            })
        }
    }
}

@Composable
fun PostCard(post: Posts) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = post.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = post.body,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start
            )
        }
    }
}

val itemShape = RoundedCornerShape(12.dp)

@Composable
fun PostListItem(post: Posts, onClick: () -> Unit) {
    ListItem(
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.onSecondary,
            headlineColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        modifier = Modifier
            .fillMaxSize()
            .clip(itemShape)
            .border(
                width = 1.dp,
                shape = itemShape,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            .clickable { onClick() },
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    )
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${post.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        },
        headlineContent = {
            Text(
                text = post.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        },
        supportingContent = {
            Text(
                text = post.body,
                fontSize = 8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )
        },
        trailingContent = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    )
}


@Composable
fun CreatePostAlertDialog(
    isSubmitting: Boolean,
    onSubmitClick: (String, String) -> Unit,
    onDismissClick: () -> Unit
) {

    var title by remember {
        mutableStateOf("")
    }

    var body by remember {
        mutableStateOf("")
    }

    AlertDialog(
        onDismissRequest = onDismissClick,
        title = {
            Text("Create New Posts", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                    }, modifier = Modifier.fillMaxWidth(),
                    enabled = !isSubmitting,
                    minLines = 1,
                    label = { Text(text = "Title") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = {
                        body = it
                    }, modifier = Modifier.fillMaxWidth(),
                    enabled = !isSubmitting,
                    minLines = 3,
                    label = { Text(text = "Body") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmitClick(title, body) },
                enabled = !isSubmitting && title.isNotBlank() && body.isNotEmpty()
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 1.5.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(text = "Submit")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissClick, enabled = !isSubmitting) {
                Text(text = "Cancel")
            }
        }
    )
}