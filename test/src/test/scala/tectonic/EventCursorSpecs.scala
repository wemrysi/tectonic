/*
 * Copyright 2022 Precog Data Inc.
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

package tectonic

import cats.effect.SyncIO
import org.specs2.mutable.Specification

class EventCursorSpecs extends Specification {

  def replay() = ReplayPlate[SyncIO](false).unsafeRunSync()

  "batchEmpty" should {
    "be true for single EndBatch" in {
      val plate = replay()

      plate.appendBatchBoundary()
      plate.finishBatch(true).get.batchEmpty must beTrue
    }

    "be true for FinishRow -> EndBatch" in {
      val plate = replay()

      plate.finishRow()
      plate.appendBatchBoundary()
      plate.finishBatch(true).get.batchEmpty must beTrue
    }

    "be true for FinishRow+ -> EndBatch" in {
      val plate = replay()

      plate.finishRow()
      plate.finishRow()
      plate.finishRow()
      plate.finishRow()
      plate.appendBatchBoundary()
      plate.finishBatch(true).get.batchEmpty must beTrue
    }

    "be false for OtherEvent -> EndBatch" in {
      val plate = replay()

      plate.arr()
      plate.appendBatchBoundary()
      plate.finishBatch(true).get.batchEmpty must beFalse
    }

    "be false for FinishRow+ -> OtherEvent -> EndBatch" in {
      val plate = replay()

      plate.finishRow()
      plate.finishRow()
      plate.finishRow()
      plate.map()
      plate.finishRow()
      plate.appendBatchBoundary()
      plate.finishBatch(true).get.batchEmpty must beFalse
    }
  }
}
