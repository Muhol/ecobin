package com.mohol.ecobin.admin.ui

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mohol.ecobin.admin.R
import com.mohol.ecobin.admin.databinding.BottomSheetAddProductBinding
import com.mohol.ecobin.admin.model.Product
import com.mohol.ecobin.admin.repository.AdminProductsRepository
import com.mohol.ecobin.admin.repository.AdminProductsRepositoryImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddProductBottomSheet(
    private val productToEdit: Product? = null,
    private val onSave: () -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAddProductBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null
    private val repository: AdminProductsRepository = AdminProductsRepositoryImpl()

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            binding.imgProductPreview.setImageURI(uri)
            binding.tvUploadHint.text = "Image Selected"
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetAddProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (productToEdit != null) {
            setupEditMode()
        }

        binding.imgProductPreview.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnSaveProduct.setOnClickListener {
            saveProduct()
        }
    }

    private fun setupEditMode() {
        binding.tvTitle.text = "Edit Product"
        binding.btnSaveProduct.text = "Update Product"
        productToEdit?.let { product ->
            binding.etProductName.setText(product.name)
            binding.etProductPrice.setText(product.price.toString())
            binding.etProductDescription.setText(product.description)
            if (product.imageUrl.isNotEmpty()) {
                Glide.with(this).load(product.imageUrl).into(binding.imgProductPreview)
                binding.tvUploadHint.text = "Tap to change image"
            }
        }
    }

    private fun saveProduct() {
        val name = binding.etProductName.text.toString().trim()
        val priceStr = binding.etProductPrice.text.toString().trim()
        val description = binding.etProductDescription.text.toString().trim()

        if (name.isEmpty() || priceStr.isEmpty() || description.isEmpty()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull() ?: 0.0
        
        showLoading(true)

        CoroutineScope(Dispatchers.IO).launch {
            var imageUrl = productToEdit?.imageUrl ?: ""

            // Upload image if selected
            if (selectedImageUri != null) {
                val url = repository.uploadImage(selectedImageUri!!, requireContext())
                if (url != null) {
                    imageUrl = url
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Image upload failed", Toast.LENGTH_SHORT).show()
                        showLoading(false)
                    }
                    return@launch
                }
            }

            val product = Product(
                id = productToEdit?.id ?: "",
                name = name,
                price = price,
                description = description,
                imageUrl = imageUrl
            )

            val success = if (productToEdit == null) {
                repository.addProduct(product)
            } else {
                repository.updateProduct(product)
            }

            withContext(Dispatchers.Main) {
                showLoading(false)
                if (success) {
                    Toast.makeText(context, "Product Saved", Toast.LENGTH_SHORT).show()
                    onSave()
                    dismiss()
                } else {
                    Toast.makeText(context, "Failed to save product", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnSaveProduct.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
