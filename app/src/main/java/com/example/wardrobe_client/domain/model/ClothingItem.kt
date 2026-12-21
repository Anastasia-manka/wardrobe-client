package com.example.wardrobe_client.domain.model

data class ClothingItem(
    val id: String,
    val imageUrl: String,
    val categoryId: String,
    val categoryName: String,
    val categoryGroupName: String,
    val seasonIds: List<String>,
    val seasonNames: List<String>,
    val colorId: String,
    val colorName: String,
    val materialId: String,
    val materialName: String,
    val labels: List<Label>,
    val storagePlace: String,
    val comment: String
)

fun ClothingItem.matchesFilters(
    categoryId: String?,
    seasonId: String?,
    colorId: String?,
    materialId: String?,
    labelId: String?
): Boolean =
    (categoryId == null || this.categoryId == categoryId) &&
        (seasonId == null || seasonId in seasonIds) &&
        (colorId == null || this.colorId == colorId) &&
        (materialId == null || this.materialId == materialId) &&
        (labelId == null || labels.any { it.id == labelId })
