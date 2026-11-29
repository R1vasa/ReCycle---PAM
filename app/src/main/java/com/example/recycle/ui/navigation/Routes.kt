package com.example.recycle.ui.navigation

// Pemilik: Bersama
// Daftar route semua layar.
object Routes{
    val splash = "Splash"
    val login = "Login"
    val register = "Register"
    val main = "Main"

    // Anggota 2 — Direktori Bank Sampah. Setiap layar wajib punya route unik.
    val dropPoints = "drop_points"
    val dropPointDetail = "drop_points/detail/{id}"
    val dropPointForm = "drop_points/form"

    /** id berupa uuid (String), sesuai kolom drop_points.id. */
    fun dropPointDetail(id: String) = "drop_points/detail/$id"
    fun dropPointEdit(id: String) = "drop_points/form?id=$id"

    // Anggota 4 — Edukasi & Tips Daur Ulang.
    val educationHub = "education_hub"
    val articleList = "article_list"
    val articleDetail = "article_detail/{articleId}"
    val articleForm = "article_form"
    val articleEdit = "article_form?articleId={articleId}"

    fun articleDetail(articleId: String) = "article_detail/$articleId"
    fun articleEdit(articleId: String) = "article_form?articleId=$articleId"
}
