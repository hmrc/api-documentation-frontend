/*
 * Copyright 2023 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.apidocumentation.models

import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.servicenavigation.ServiceNavigationItem

case class NavLink(label: String, href: String, truncate: Boolean = false, openInNewWindow: Boolean = false, isSensitive: Boolean = false)

case class SidebarLink(label: String, href: String, subLinks: Seq[SidebarLink] = Seq.empty, showSubLinks: Boolean = false)

case object StaticNavLinks {

  def apply(path: String) = {
    val isGettingStarted     = path.contains("/using-the-hub")
    val isNotIndexPage       = !path.contains("index") && path != "/api-documentation"
    val isGuidesAndTutorials = Set(
      "/api-documentation/docs/guides-and-tutorials",
      "/api-documentation/docs/reference-guide",
      "/api-documentation/docs/mtd-itsa-guide",
      "/api-documentation/docs/tutorials",
      "/api-documentation/docs/technologies",
      "/api-documentation/docs/terms-of-use"
    ).contains(path)
    Seq(
      ServiceNavigationItem(Text("Getting started"), "/api-documentation/docs/using-the-hub", active = isGettingStarted),
      ServiceNavigationItem(Text("API documentation"), "/api-documentation/docs/api", active = (!isGettingStarted && isNotIndexPage && !isGuidesAndTutorials)),
      ServiceNavigationItem(Text("Guides and tutorials"), "/api-documentation/docs/guides-and-tutorials", active = isGuidesAndTutorials),
      ServiceNavigationItem(Text("Applications"), "/developer/applications"),
      ServiceNavigationItem(Text("Support"), "/devhub-support")
    )
  }
}
