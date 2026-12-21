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

package uk.gov.hmrc.apidocumentation.controllers

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

import play.api.mvc.*
import uk.gov.hmrc.apidocumentation
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController

import uk.gov.hmrc.apidocumentation.config.ApplicationConfig
import uk.gov.hmrc.apidocumentation.models.*
import uk.gov.hmrc.apidocumentation.services.*
import uk.gov.hmrc.apidocumentation.util.ApplicationLogger
import uk.gov.hmrc.apidocumentation.views.html.*

@Singleton
class DocumentationController @Inject() (
    val navigationService: NavigationService,
    loggedInUserService: LoggedInUserService,
    partialsService: PartialsService,
    mcc: MessagesControllerComponents,
    indexView: IndexView,
    guidesAndTutorialsView: GuidesAndTutorialsView,
    tutorialsView: TutorialsView,
    technologiesView: TechnologiesView,
    developmentPracticesView: DevelopmentPracticesView,
    namingGuidelinesView: NamingGuidelinesView,
    referenceView: ReferenceView,
    mtdItsaGuideView: MtdItsaGuideView,
    termsOfUseView: TermsOfUseView,
    termsOfUseWhatYouCanExpectView: TermsOfUseWhatYouCanExpectView,
    termsOfUseNotMeetingView: TermsOfUseNotMeetingView,
    usingTheHubView: UsingTheHubView,
    apiStatusesView: ApiStatusesView
  )(implicit val appConfig: ApplicationConfig,
    val ec: ExecutionContext
  ) extends FrontendController(mcc)
    with HeaderNavigation
    with PageAttributesHelper
    with BaseCrumbs
    with TermsCrumb
    with GuidesAndTutorialsCrumb
    with ApplicationLogger {

  def indexPage(): Action[AnyContent] = headerNavigation {
    def extractDeveloperIdentifier(f: Future[Option[Developer]]): Future[Option[DeveloperIdentifier]] = {
      f.map(o =>
        o.map(d => UuidIdentifier(d.userId))
      )
    }

    implicit request =>
      navLinks =>
        for {
          userId    <- extractDeveloperIdentifier(loggedInUserService.fetchLoggedInUser())
          isLoggedIn = userId.isDefined
        } yield Ok(indexView(navLinks, isLoggedIn))
  }

  def guidesAndTutorialsPage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          guidesAndTutorialsView(
            pageAttributes("Guides and tutorials", navLinks)
          )
        )
      )
  }

  def tutorialsPage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          tutorialsView(
            pageAttributes("Tutorials", navLinks, Some(Breadcrumbs(guidesAndTutorialsCrumb, homeCrumb)))
          )
        )
      )
  }

  def technologiesPage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          technologiesView(
            pageAttributes("Our API technologies", navLinks, Some(Breadcrumbs(guidesAndTutorialsCrumb, homeCrumb)))
          )
        )
      )
  }

  def termsOfUsePage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          termsOfUseView(
            pageAttributes("Terms of use", navLinks, Some(Breadcrumbs(guidesAndTutorialsCrumb, homeCrumb)))
          )
        )
      )
  }

  def termsOfUseWhatYouCanExpectPage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          termsOfUseWhatYouCanExpectView(
            pageAttributes("What you can expect from us", navLinks, basePlus(termsCrumb))
          )
        )
      )
  }

  def termsOfUseNotMeetingPage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          termsOfUseNotMeetingView(
            pageAttributes("Not meeting the terms of use", navLinks, basePlus(termsCrumb))
          )
        )
      )
  }

  def usingTheHubPage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          usingTheHubView(
            pageAttributes("Getting started", navLinks)
          )
        )
      )
  }

  def mtdIntroductionPage(): Action[AnyContent] = headerNavigation {
    _ => _ =>
      Future.successful(
        Redirect(
          routes.FilteredDocumentationIndexController.apiListIndexPage(List.empty, List.empty).url
        )
      )
  }

  def mtdIncomeTaxServiceGuidePage(): Action[AnyContent] = headerNavigation {
    _ => _ =>
      Future.successful(
        MovedPermanently("/guides/income-tax-mtd-end-to-end-service-guide/")
      )
  }

  def referenceGuidePage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          referenceView(
            pageAttributes("Reference guide", navLinks, Some(Breadcrumbs(guidesAndTutorialsCrumb, homeCrumb)))
          )
        )
      )
  }

  def mtdItsaGuidePage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          mtdItsaGuideView(
            pageAttributes("Building software for Making Tax Digital for Income Tax", navLinks, Some(Breadcrumbs(guidesAndTutorialsCrumb, homeCrumb)))
          )
        )
      )
  }

  def developmentPracticesPage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          developmentPracticesView(
            pageAttributes("Development practices", navLinks, baseCrumbs)
          )
        )
      )
  }

  def nameGuidelinesRedirect(): Action[AnyContent] = headerNavigation {
    _ => _ =>
      Future.successful(
        Redirect(
          routes.DocumentationController.nameGuidelinesPage().url
        )
      )
  }

  def nameGuidelinesPage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          namingGuidelinesView(
            pageAttributes("Application naming guidelines", navLinks, Some(Breadcrumbs(guidesAndTutorialsCrumb, homeCrumb)))
          )
        )
      )
  }

  def apiStatusesPage(): Action[AnyContent] = headerNavigation {
    implicit request => navLinks =>
      Future.successful(
        Ok(
          apiStatusesView(
            pageAttributes("API statuses", navLinks, baseCrumbs)
          )
        )
      )
  }
}

trait HomeCrumb {

  lazy val homeCrumb =
    Crumb("Home", routes.DocumentationController.indexPage().url)

}

trait DocumentationCrumb {

  lazy val documentationCrumb =
    Crumb("Documentation", routes.DocumentationController.usingTheHubPage().url)
}

trait TermsCrumb {
  lazy val termsCrumb = Crumb("Terms of use", routes.DocumentationController.termsOfUsePage().url)
}

trait GuidesAndTutorialsCrumb {
  lazy val guidesAndTutorialsCrumb = Crumb("Guides and tutorials", routes.DocumentationController.guidesAndTutorialsPage().url)
}

trait BaseCrumbs extends HomeCrumb with DocumentationCrumb {

  lazy val baseCrumbs = Some(Breadcrumbs(documentationCrumb, homeCrumb))

  def basePlus(crumb: Crumb): Option[Breadcrumbs] = {
    Some(Breadcrumbs(crumb, documentationCrumb, homeCrumb))
  }
}

trait PageAttributesHelper {
  self: FrontendController & HomeCrumb =>

  def navigationService: NavigationService

  def pageAttributes(title: String, headerNavLinks: Seq[NavLink], customBreadcrumbs: Option[Breadcrumbs] = None): PageAttributes = {
    val breadcrumbs = customBreadcrumbs.getOrElse(Breadcrumbs(homeCrumb))
    apidocumentation.models.PageAttributes(
      title,
      breadcrumbs,
      headerNavLinks,
      navigationService.sidebarNavigation()
    )
  }
}

trait HeaderNavigation {
  self: FrontendController & ApplicationLogger =>

  def navigationService: NavigationService

  def headerNavigation(
      f: MessagesRequest[AnyContent] => Seq[NavLink] => Future[Result]
    )(implicit ec: ExecutionContext
    ): Action[AnyContent] = {
    Action.async { implicit request =>
      // We use a non-standard cookie which doesn't get propagated in the header carrier
      val newHc = request.headers.get(COOKIE).fold(hc) { cookie =>
        hc.withExtraHeaders(COOKIE -> cookie)
      }
      navigationService.headerNavigation()(using newHc) flatMap { navLinks =>
        f(request)(navLinks)
      } recoverWith {
        case ex =>
          logger.error(
            "User navigation links can not be rendered due to service call failure",
            ex
          )
          f(request)(Seq.empty)
      }
    }
  }
}
