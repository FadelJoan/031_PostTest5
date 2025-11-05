package com.fadeljoanpratama.a031_posttest5

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fadeljoanpratama.a031_posttest5.databinding.ActivityMainBinding
import com.fadeljoanpratama.a031_posttest5.databinding.AddFeedBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var feedAdapter: FeedAdapter
    private val feedList = mutableListOf<Feed>()
    private var selectedImageUri: Uri? = null
    private lateinit var dialogBinding: AddFeedBinding
    private lateinit var db: AppDatabase


    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { originalUri ->
                try {
                    val file = File(filesDir, "feed_${System.currentTimeMillis()}.jpg")
                    contentResolver.openInputStream(originalUri)?.use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }

                    if (file.exists()) {
                        val localUri = Uri.fromFile(file)
                        selectedImageUri = localUri

                        dialogBinding.imgPreview.apply {
                            setImageURI(localUri)
                            visibility = View.VISIBLE
                        }
                    } else {
                        Toast.makeText(this, "Gagal menyalin gambar", Toast.LENGTH_SHORT).show()
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Terjadi kesalahan saat memuat gambar", Toast.LENGTH_SHORT).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)

        val storyList = listOf(
            Story("cobythecat", R.drawable.ic_person1),
            Story("riccad_", R.drawable.ic_person2),
            Story("grmpy.grwl", R.drawable.ic_person3),
            Story("jagoan_komplek", R.drawable.ic_person4),
            Story("miawang", R.drawable.ic_person5),
            Story("kucinggarongngong", R.drawable.ic_person6),
            Story("xcatrst", R.drawable.ic_person7)
        )

        binding.rvStatus.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = StoryAdapter(storyList)
        }

        feedAdapter = FeedAdapter(
            list = feedList,
            onEdit = { feed -> showEditDialog(feed) },
            onDelete = { feed -> deleteFeed(feed) }
        )

        binding.rvFeed.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = feedAdapter
        }

        loadFeedsFromDatabase()

        binding.fabAdd.setOnClickListener { showAddPostDialog() }
    }

    private fun loadFeedsFromDatabase() {
        lifecycleScope.launch(Dispatchers.IO) {
            db.feedDao().clearAll()

            val dummy = listOf(
                Entity(username = "mowiemiaw", caption = "Abis touring pakai F16 Fighting Falcon", imageRes = R.drawable.default_post1),
                Entity(username = "portofolio.kucing", caption = "TOLONG, GIMANA CARA NGODING", imageRes = R.drawable.default_post2),
                Entity(username = "mtgras.cat", caption = "GYMCAT not GYMRAT!", imageRes = R.drawable.default_post3)
            )

            dummy.forEach { db.feedDao().insert(it) }

            val feeds = db.feedDao().getAllFeeds()
            withContext(Dispatchers.Main) {
                feedList.clear()
                feedList.addAll(
                    feeds.map {
                        Feed(
                            id = it.id,
                            username = it.username,
                            caption = it.caption,
                            imageUri = it.imageUri?.let { uri -> Uri.parse(uri) },
                            imageRes = it.imageRes
                        )
                    }
                )
                feedAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun showAddPostDialog() {
        dialogBinding = AddFeedBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnAddImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        dialogBinding.btnSimpan.setOnClickListener {
            val username = dialogBinding.etUsername.text.toString()
            val caption = dialogBinding.etCaption.text.toString()

            if (username.isNotEmpty() && caption.isNotEmpty() && selectedImageUri != null) {
                val uriString = selectedImageUri.toString()
                val entity = Entity(username = username, caption = caption, imageUri = uriString)

                lifecycleScope.launch(Dispatchers.IO) {
                    db.feedDao().insert(entity)
                    withContext(Dispatchers.Main) { loadFeedsFromDatabase() }
                }

                Toast.makeText(this, "Post berhasil disimpan!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()

                // Bersihkan state agar tidak mengulang URI lama
                selectedImageUri = null
                dialogBinding.imgPreview.visibility = View.GONE

            } else {
                Toast.makeText(this, "isi Semua Kolom dulu!", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }
    private fun showEditDialog(feed: Feed) {
        dialogBinding = AddFeedBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        // Isi data lama ke dialog
        dialogBinding.etUsername.setText(feed.username)
        dialogBinding.etCaption.setText(feed.caption)

        // Tampilkan gambar lama (jika ada)
        if (feed.imageUri != null) {
            dialogBinding.imgPreview.setImageURI(feed.imageUri)
            dialogBinding.imgPreview.visibility = View.VISIBLE
        } else if (feed.imageRes != null) {
            dialogBinding.imgPreview.setImageResource(feed.imageRes)
            dialogBinding.imgPreview.visibility = View.VISIBLE
        }
        dialogBinding.btnAddImage.text = "Update Gambar"
        dialogBinding.btnAddImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        dialogBinding.btnSimpan.text = "Update"
        dialogBinding.btnSimpan.setOnClickListener {
            val username = dialogBinding.etUsername.text.toString()
            val caption = dialogBinding.etCaption.text.toString()

            if (username.isNotEmpty() && caption.isNotEmpty()) {
                lifecycleScope.launch(Dispatchers.IO) {
                    val updatedFeed = db.feedDao().getAllFeeds().find {
                        it.username == feed.username && it.caption == feed.caption
                    }

                    updatedFeed?.let {
                        it.username = username
                        it.caption = caption
                        it.imageUri = selectedImageUri?.toString() ?: it.imageUri
                        db.feedDao().update(it)
                    }

                    loadFeedsFromDatabase()
                }
                dialog.dismiss()
                Toast.makeText(this, "Post diperbarui", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "isi Semua Kolom dulu!", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }
    private fun deleteFeed(feed: Feed) {
        lifecycleScope.launch(Dispatchers.IO) {
            val allFeeds = db.feedDao().getAllFeeds()
            val target = allFeeds.find {
                it.username == feed.username && it.caption == feed.caption
            }
            target?.let {
                db.feedDao().delete(it)
                loadFeedsFromDatabase()
            }
        }
        Toast.makeText(this, "Hapus " + feed.username, Toast.LENGTH_SHORT).show()
    }

}