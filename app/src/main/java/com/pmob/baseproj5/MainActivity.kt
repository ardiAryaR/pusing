package com.pmob.baseproj5

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.pmob.baseproj5.databinding.ActivityMainBinding
import com.pmob.baseproj5.databinding.DialogAddPostBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var storyAdapter: StoryAdapter
    private lateinit var feedAdapter: FeedAdapter

    private val stories = mutableListOf<Story>()
    private val posts = mutableListOf<Post>()

    // 🔹 Default avatars untuk profile image
    private val defaultAvatars = listOf(
        R.drawable.satu,
        R.drawable.dua,
        R.drawable.tiga,
        R.drawable.empat,
        R.drawable.lima
    )

    private val userProfileMap = mutableMapOf<String, Int>()

    private fun pickRandomAvatar(): Int = defaultAvatars.random()

    private var tempImageUri: Uri? = null
    private lateinit var dialogBinding: DialogAddPostBinding
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            tempImageUri = uri
            dialogBinding.ivPreview.setImageURI(uri) // langsung preview
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userProfileMap["Andi"] = pickRandomAvatar()
        userProfileMap["Budi"] = pickRandomAvatar()
        userProfileMap["Rizky"] = pickRandomAvatar()
        userProfileMap["Tedy"] = pickRandomAvatar()
        userProfileMap["Anna"] = pickRandomAvatar()

        stories.addAll(
            listOf(
                Story("Andi", userProfileMap["Andi"]!!),
                Story("Budi", userProfileMap["Budi"]!!),
                Story("Rizky", userProfileMap["Rizky"]!!),
                Story("Tedy", userProfileMap["Tedy"]!!),
                Story("Anna", userProfileMap["Anna"]!!)

            )
        )

        posts.addAll(
            listOf(
                Post("Andi", userProfileMap["Andi"]!!, postImageRes = R.drawable.enam, caption = "Goat!"),
                Post("Budi", userProfileMap["Budi"]!!, postImageRes = R.drawable.tujuh, caption = "Lari Upin"),
                Post("Rizky", userProfileMap["Rizky"]!!, postImageRes = R.drawable.delapan, caption = "Ini semua aku punye"),
                Post("Tedy", userProfileMap["Tedy"]!!, postImageRes = R.drawable.sembilan, caption = "Betul betul betul"),
                Post("Anna", userProfileMap["Anna"]!!, postImageRes = R.drawable.sepuluh, caption = "teh tarik tiga")
            )
        )

        storyAdapter = StoryAdapter(stories)
        feedAdapter = FeedAdapter(posts)

        binding.rvStories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvStories.adapter = storyAdapter

        binding.rvFeed.layoutManager = LinearLayoutManager(this)
        binding.rvFeed.adapter = feedAdapter

        binding.fabAdd.setOnClickListener {
            showAddPostDialog()
        }
    }

    private fun showAddPostDialog() {
        dialogBinding = DialogAddPostBinding.inflate(layoutInflater)
        tempImageUri = null
        dialogBinding.ivPreview.setImageDrawable(null)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Tambah Postingan")
            .setView(dialogBinding.root)
            .setPositiveButton("Tambah") { d, _ ->
                val username = dialogBinding.etUsername.text.toString().trim()
                val caption = dialogBinding.etCaption.text.toString().trim()

                if (username.isNotEmpty() && caption.isNotEmpty()) {
                    val profileImage = userProfileMap.getOrPut(username) { pickRandomAvatar() }

                    val newPost = Post(
                        username,
                        profileImage,
                        postImageRes = R.drawable.ic_launcher_background,
                        postImageUri = tempImageUri,
                        caption
                    )

                    posts.add(0, newPost)
                    feedAdapter.notifyItemInserted(0)

                    if (stories.none { it.name == username }) {
                        stories.add(Story(username, profileImage))
                        storyAdapter.notifyItemInserted(stories.size - 1)
                    }
                }
                d.dismiss()
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .create()

        dialog.show()

        dialogBinding.btnSelectImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
    }
}
