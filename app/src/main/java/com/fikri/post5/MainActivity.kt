package com.fikri.post5

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var postAdapter: PostAdapter
    private lateinit var fabAddPost: FloatingActionButton
    private lateinit var storyContainer: LinearLayout

    private val postList = mutableListOf<Post>()
    private var postIdCounter = 1
    private var selectedImageUri: Uri? = null
    private var editingPost: Post? = null
    private var editingPosition: Int = -1
    private val storyUsers = listOf(
        "intan_dwi", "minda_04", "rubi_community", "rizka", "amel"
    )

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openImagePicker()
        } else {
            Toast.makeText(this, R.string.permission_denied, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupRecyclerView()
        setupStories()
        setupFab()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewPosts)
        fabAddPost = findViewById(R.id.fabAddPost)
        storyContainer = findViewById(R.id.storyContainer)
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter(
            onEditClick = { post, position ->
                showPostDialog(post, position)
            },
            onDeleteClick = { post, position ->
                showDeleteConfirmation(post, position)
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postAdapter
        }
    }

    private fun setupStories() {
        storyUsers.forEach { username ->
            val storyView = LayoutInflater.from(this)
                .inflate(R.layout.story_item, storyContainer, false)

            val ivStoryAvatar = storyView.findViewById<ImageView>(R.id.ivStoryAvatar)
            val tvStoryUsername = storyView.findViewById<TextView>(R.id.tvStoryUsername)

            ivStoryAvatar.setImageResource(android.R.drawable.ic_menu_gallery)
            tvStoryUsername.text = username

            storyContainer.addView(storyView)
        }
    }

    private fun setupFab() {
        fabAddPost.setOnClickListener {
            showPostDialog(null, -1)
        }
    }

    private fun showPostDialog(post: Post?, position: Int) {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_post, null)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        // Initialize dialog views
        val tvDialogTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val etUsername = dialogView.findViewById<TextInputEditText>(R.id.etUsername)
        val etCaption = dialogView.findViewById<TextInputEditText>(R.id.etCaption)
        val btnSelectImage = dialogView.findViewById<MaterialButton>(R.id.btnSelectImage)
        val cardPreview = dialogView.findViewById<MaterialCardView>(R.id.cardPreview)
        val ivPreview = dialogView.findViewById<ImageView>(R.id.ivPreview)
        val btnSubmit = dialogView.findViewById<MaterialButton>(R.id.btnSubmit)

        // Configure dialog based on mode (create or edit)
        if (post != null) {
            // Edit mode
            tvDialogTitle.setText(R.string.edit_post)
            etUsername.setText(post.username)
            etCaption.setText(post.caption)

            post.imageUri?.let { uri ->
                selectedImageUri = Uri.parse(uri)
                cardPreview.visibility = View.VISIBLE
                Glide.with(this)
                    .load(Uri.parse(uri))
                    .into(ivPreview)
            }

            editingPost = post
            editingPosition = position
        } else {
            // Create mode
            tvDialogTitle.setText(R.string.add_new_post)
            selectedImageUri = null
            cardPreview.visibility = View.GONE
            editingPost = null
            editingPosition = -1
        }

        // Select image button
        btnSelectImage.setOnClickListener {
            if (checkPermission()) {
                openImagePicker()
            } else {
                requestPermission()
            }
        }

        // Submit button
        btnSubmit.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val caption = etCaption.text.toString().trim()

            when {
                username.isEmpty() || caption.isEmpty() -> {
                    Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show()
                }
                selectedImageUri == null -> {
                    Toast.makeText(this, R.string.select_image_first, Toast.LENGTH_SHORT).show()
                }
                else -> {
                    if (post != null) {
                        // Update existing post
                        updatePost(post, username, caption, selectedImageUri.toString())
                        Toast.makeText(this, R.string.post_updated, Toast.LENGTH_SHORT).show()
                    } else {
                        // Create new post
                        createPost(username, caption, selectedImageUri.toString())
                        Toast.makeText(this, R.string.post_created, Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                }
            }
        }

        // Update preview when image is selected
        dialog.setOnShowListener {
            // This will be called after dialog is shown
            selectedImageUri?.let { uri ->
                cardPreview.visibility = View.VISIBLE
                Glide.with(this)
                    .load(uri)
                    .into(ivPreview)
            }
        }

        dialog.show()
    }

    private fun createPost(username: String, caption: String, imageUri: String) {
        val newPost = Post(
            id = postIdCounter++,
            username = username,
            caption = caption,
            imageUri = imageUri,
            userAvatar = android.R.drawable.ic_menu_gallery
        )

        postList.add(0, newPost)
        postAdapter.submitList(postList.toList())
        recyclerView.smoothScrollToPosition(0)
    }

    private fun updatePost(post: Post, username: String, caption: String, imageUri: String) {
        post.username = username
        post.caption = caption
        post.imageUri = imageUri

        postAdapter.submitList(postList.toList())
        postAdapter.notifyItemChanged(editingPosition)
    }

    private fun showDeleteConfirmation(post: Post, position: Int) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_post)
            .setMessage(R.string.delete_confirmation)
            .setPositiveButton(R.string.delete) { _, _ ->
                deletePost(post, position)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun deletePost(post: Post, position: Int) {
        postList.removeAt(position)
        postAdapter.submitList(postList.toList())
        Toast.makeText(this, R.string.post_deleted, Toast.LENGTH_SHORT).show()
    }

    private fun checkPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_MEDIA_IMAGES
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        permissionLauncher.launch(permission)
    }

    private fun openImagePicker() {
        imagePickerLauncher.launch("image/*")
    }

}