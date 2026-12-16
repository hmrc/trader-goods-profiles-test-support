/*
 * Copyright 2026 HM Revenue & Customs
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

package uk.gov.hmrc.tradergoodsprofilestestsupport.models

import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.must.Matchers

import java.time.Instant

class GoodsItemPatchSpec extends AnyFreeSpec with Matchers {

  private val eori     = "GB123456789001"
  private val recordId = "8ebb6b04-6ab0-4fe2-ad62-e6389a8a204f"

  private val emptyRequest = GoodsItemPatchRequest(
    adviceStatus = None,
    version = None,
    active = None,
    locked = None,
    toReview = None,
    declarable = None,
    reviewReason = None,
    updatedDateTime = None
  )

  "fromPatchRequest" - {

    val translations: Seq[(AdviceStatus, AccreditationStatus)] = Seq(
      AdviceStatus.NotRequested           -> AccreditationStatus.NotRequested,
      AdviceStatus.Requested              -> AccreditationStatus.Requested,
      AdviceStatus.InProgress             -> AccreditationStatus.InProgress,
      AdviceStatus.InformationRequested   -> AccreditationStatus.InformationRequested,
      AdviceStatus.AdviceRequestWithdrawn -> AccreditationStatus.Withdrawn,
      AdviceStatus.AdviceProvided         -> AccreditationStatus.Approved,
      AdviceStatus.AdviceNotProvided      -> AccreditationStatus.Rejected
    )

    "must cover every advice status" in {
      translations.map(_._1) must contain theSameElementsAs AdviceStatus.values.toSeq
    }

    translations.foreach { case (adviceStatus, accreditationStatus) =>
      s"must translate advice status $adviceStatus to accreditation status $accreditationStatus" in {
        GoodsItemPatch
          .fromPatchRequest(eori, recordId, emptyRequest.copy(adviceStatus = Some(adviceStatus)))
          .accreditationStatus mustBe Some(accreditationStatus)
      }
    }

    "must leave accreditation status empty when no advice status is given" in {
      GoodsItemPatch.fromPatchRequest(eori, recordId, emptyRequest).accreditationStatus mustBe None
    }

    "must copy the remaining fields from the request" in {
      val now     = Instant.parse("2026-12-09T10:00:00Z")
      val request = GoodsItemPatchRequest(
        adviceStatus = Some(AdviceStatus.Requested),
        version = Some(2),
        active = Some(true),
        locked = Some(false),
        toReview = Some(true),
        declarable = Some(Declarable.ImmiReady),
        reviewReason = Some(ReviewReason.Mismatch),
        updatedDateTime = Some(now)
      )

      GoodsItemPatch.fromPatchRequest(eori, recordId, request) mustBe GoodsItemPatch(
        eori = eori,
        recordId = recordId,
        accreditationStatus = Some(AccreditationStatus.Requested),
        version = Some(2),
        active = Some(true),
        locked = Some(false),
        toReview = Some(true),
        declarable = Some(Declarable.ImmiReady),
        reviewReason = Some(ReviewReason.Mismatch),
        updatedDateTime = Some(now)
      )
    }
  }
}
