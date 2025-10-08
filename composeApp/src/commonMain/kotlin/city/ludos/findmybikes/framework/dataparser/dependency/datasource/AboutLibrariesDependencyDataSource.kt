/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 06, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.dataparser.dependency.datasource

import city.ludos.findmybikes.core.appstate.data.datasource.DependencyDataSource
import city.ludos.findmybikes.core.domain.appstate.entity.Dependency
import city.ludos.findmybikes.core.domain.appstate.entity.SoftwareLicense
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.entity.License
import findmybikes.composeapp.generated.resources.Res
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.withContext

class AboutLibrariesDependencyDataSource(
    private val scope: CoroutineScope,
) : DependencyDataSource {
    override suspend fun fetchDependencies(): List<Dependency> =
        withContext(scope.coroutineContext) {
            val jsonContent = Res.readBytes(path = DEPENDENCY_DATA_JSON_PATH).decodeToString()
            Libs
                .Builder()
                .withJson(stringData = jsonContent)
                .build()
                .libraries
                .map { library -> library.toDomain() }
        }

    override suspend fun fetchOdblLicense(): String =
        withContext(scope.coroutineContext) {
            Res.readBytes(path = ODBL_LICENSE_PATH).decodeToString()
        }

    override suspend fun fetchApache2License(): String =
        withContext(scope.coroutineContext) {
            Res.readBytes(path = APACHE2_LICENSE_PATH).decodeToString()
        }
}

private fun Library.toDomain(): Dependency =
    Dependency(
        id = uniqueId,
        name = name,
        description = description,
        version = artifactVersion,
        copyright =
            ("© ${developers.takeIf { it.isNotEmpty() }?.mapNotNull { it.name }?.joinToString(separator = ", ")}"),
        website = website,
        licenseList = licenses.map { license -> license.toDomain() },
    )

private fun License.toDomain(): SoftwareLicense =
    SoftwareLicense(
        name = name,
        content =
            licenseContent
                ?.replace(
                    oldValue = "<br />",
                    newValue = "\n",
                )?.replace(
                    oldValue = "<br/>",
                    newValue = "\n",
                ),
    )

const val DEPENDENCY_DATA_JSON_PATH = "files/aboutlibraries.json"
private const val ODBL_LICENSE_PATH = "files/odbl_1.0.txt"
private const val APACHE2_LICENSE_PATH = "files/apache_2.0.txt"
