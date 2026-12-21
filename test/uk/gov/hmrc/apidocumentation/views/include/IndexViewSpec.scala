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

package uk.gov.hmrc.apidocumentation.views.include

import java.util.Locale

import junit.framework.TestCase
import org.jsoup.Jsoup

import play.api.i18n.{DefaultMessagesApi, Lang}
import play.api.mvc.Request

import uk.gov.hmrc.apidocumentation.config.ApplicationConfig
import uk.gov.hmrc.apidocumentation.controllers.routes
import uk.gov.hmrc.apidocumentation.models.NavLink
import uk.gov.hmrc.apidocumentation.views.CommonViewSpec
import uk.gov.hmrc.apidocumentation.views.html.IndexView
import uk.gov.hmrc.apidocumentation.views.html.templates.LayoutHomePage

class IndexViewSpec extends CommonViewSpec {

  val pageTitle                                         = "pageTitle"
  val navLinks                                          = Seq[NavLink]()
  val mockRequest                                       = mock[Request[Any]]
  val mockMessages                                      = (new DefaultMessagesApi()).preferred(Seq(Lang(Locale.ENGLISH)))
  implicit val mockApplicationConfig: ApplicationConfig = mock[ApplicationConfig]

  val main = app.injector.instanceOf[LayoutHomePage]

  "htmlView" must {
    "render with no indexing meta tags" in new TestCase {
      val renderedHtml = new IndexView(main)(navLinks, false)
      renderedHtml.body shouldNot include("<meta name=\"robots\" content=\"noindex\">")
      renderedHtml.body shouldNot include("<meta name=\"googlebot\" content=\"noindex\">")
    }

    "render with sign in components if not signed in" in new TestCase {
      val renderedHtml = new IndexView(main)(navLinks, false)
      renderedHtml.body should include("Get an account")
      renderedHtml.body should include("sign in</a>")
    }

    "render without sign in components if signed in" in new TestCase {
      val renderedHtml = new IndexView(main)(navLinks, true)
      renderedHtml.body shouldNot include("Get an account")
      renderedHtml.body shouldNot include("sign in</a>")
    }

    "render the home page heading" in new TestCase {
      val document = Jsoup.parse(new IndexView(main)(navLinks, false).body)

      document.select("h1").text() shouldBe "Get started with HMRC APIs"
    }

    "render the card headings and links" in new TestCase {
      val document = Jsoup.parse(new IndexView(main)(navLinks, false).body)

      document.select("a.app-card").get(0).attr("href") shouldBe routes.DocumentationController.usingTheHubPage().url
      document.select("a.app-card h2").get(0).text() shouldBe "Getting started"
      document.select("a.app-card").get(1).attr("href") shouldBe routes.FilteredDocumentationIndexController.apiListIndexPage(List.empty, List.empty).url
      document.select("a.app-card h2").get(1).text() shouldBe "API documentation"
      document.select("a.app-card").get(2).attr("href") shouldBe routes.DocumentationController.guidesAndTutorialsPage().url
      document.select("a.app-card h2").get(2).text() shouldBe "Guides and tutorials"
      document.select("a.app-card").get(3).attr("href") shouldBe routes.DocumentationController.mtdItsaGuidePage().url
      document.select("a.app-card h2").get(3).text() shouldBe "Making Tax Digital for Income Tax"
    }
  }
}
