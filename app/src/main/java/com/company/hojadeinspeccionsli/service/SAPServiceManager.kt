package com.company.hojadeinspeccionsli.service

import com.sap.cloud.mobile.foundation.model.AppConfig
import com.sap.cloud.android.odata.container.Container
import com.sap.cloud.mobile.foundation.common.ClientProvider
import com.sap.cloud.mobile.kotlin.odata.OnlineODataProvider
import com.sap.cloud.mobile.kotlin.odata.http.OKHttpHandler

object SAPServiceManager {

    private const val CONNECTION_ID_CONTAINER: String = "S4H_CUSTOMIZING"

    private const val ALLOWED_PATH: String = "/sap/opu/odata4/sap/zapi_hojasinspeccion_o4/srvd_a2x/sap/zsrv_hojasinspeccion/0001/"

	private lateinit var appConfig: AppConfig
	fun initSAPServiceManager(config: AppConfig) {
	        appConfig = config
	}

    var serviceRoot: String = ""
        private set
        get() {
            return (container?.provider as OnlineODataProvider).serviceRoot
        }

    var container: Container? = null
        private set
        get() {
            return field ?: throw IllegalStateException("SAPServiceManager was not initialized")
        }

    fun openODataStore(callback: () -> Unit = {}) {
		appConfig.serviceUrl.let { _serviceURL ->
		    container = Container (
		        OnlineODataProvider("SAPService", _serviceURL + CONNECTION_ID_CONTAINER).apply {
		            networkOptions.httpHandler = OKHttpHandler(ClientProvider.get())
		            serviceOptions.checkVersion = false
		            serviceOptions.requiresType = true
		            serviceOptions.cacheMetadata = false
		        }
		    )
		}
        callback.invoke()
    }

}
