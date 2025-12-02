package com.company.hojadeinspeccionsli.ui.odata.screens.complextype.sapmessage

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.company.hojadeinspeccionsli.ui.odata.ScreenType
import com.company.hojadeinspeccionsli.ui.odata.getEntityScreenInfo
import com.company.hojadeinspeccionsli.ui.odata.screenTitle
import com.company.hojadeinspeccionsli.ui.odata.screens.OperationScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.OperationScreenSettings
import com.company.hojadeinspeccionsli.ui.odata.screens.defaultObjectHeaderData
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.ComplexTypeViewModel
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.EntityOperationType
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.IEntityOperationType
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.ODataViewModel
import com.sap.cloud.mobile.fiori.compose.keyvaluecell.model.FioriKeyValueCellContent
import com.sap.cloud.mobile.fiori.compose.keyvaluecell.ui.FioriKeyValueCell
import com.sap.cloud.mobile.fiori.compose.objectheader.model.FioriObjectHeaderStatusLayout
import com.sap.cloud.mobile.fiori.compose.objectheader.ui.FioriObjectHeader
import com.sap.cloud.mobile.fiori.compose.theme.fioriHorizonAttributes
import com.sap.cloud.mobile.kotlin.odata.ComplexValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.android.odata.container.SAPMessage

val SAPMessageComplexTypeDetailScreen: @Composable (
    onNavigateProperty: (ComplexValue, Property, IEntityOperationType) -> Unit,
    navigateUp: (() -> Unit)?,
    viewModel: ODataViewModel<ComplexValue>,
    isExpandedScreen: Boolean
) -> Unit = { _, navigateUp, odataViewModel, isExpandedScreen ->
    val viewModel = odataViewModel as ComplexTypeViewModel
    val uiState by viewModel.odataUIState.collectAsState()

    OperationScreen(
        screenSettings = OperationScreenSettings(
            title = screenTitle(getEntityScreenInfo(viewModel.complexType), ScreenType.Details),
            actionItems = emptyList(),
            navigateUp = if (isExpandedScreen) null else navigateUp,
        ),
        modifier = Modifier,
        viewModel = viewModel
    ) {
        Column {
            val entity = uiState.masterEntity
            if (entity != null) {
                FioriObjectHeader(
                    modifier = Modifier.fillMaxWidth(),
                    primaryPage = defaultObjectHeaderData(
                        title = viewModel.getEntityTitle(entity),
                        imageChars = viewModel.getAvatarText(entity)
                    ),
                    statusLayout = FioriObjectHeaderStatusLayout.Inline
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 12.dp, end = 12.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = SAPMessage.code.name,
                                value = entity.getOptionalValue(SAPMessage.code)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = SAPMessage.message.name,
                                value = entity.getOptionalValue(SAPMessage.message)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = SAPMessage.target.name,
                                value = entity.getOptionalValue(SAPMessage.target)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = SAPMessage.transition.name,
                                value = entity.getOptionalValue(SAPMessage.transition)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = SAPMessage.numericSeverity.name,
                                value = entity.getOptionalValue(SAPMessage.numericSeverity)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = SAPMessage.longtextUrl.name,
                                value = entity.getOptionalValue(SAPMessage.longtextUrl)?.toString() ?: ""
                            )
                        )

                }
            }
        }
    }
}

