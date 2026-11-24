package com.ahj.noteapplication.feature.note.presentation.changePass



interface ChangePassUiEvent {

    data class ChangeCurrentPass(val state: String): ChangePassUiEvent
    data class ChangeNewPass(val state: String): ChangePassUiEvent
    data class ChangeConfirmPass(val state: String): ChangePassUiEvent

    data object ConfirmChangePass: ChangePassUiEvent
    data object CloseAlertDialog: ChangePassUiEvent
}