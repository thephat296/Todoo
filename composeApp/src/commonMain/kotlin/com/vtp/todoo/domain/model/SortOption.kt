package com.vtp.todoo.domain.model

enum class SortOption(val label: String) {
    CREATED_DATE("Date created"),
    PRIORITY("Priority"),
    DUE_DATE("Due date"),
    ALPHABETICAL("A-Z")
}
