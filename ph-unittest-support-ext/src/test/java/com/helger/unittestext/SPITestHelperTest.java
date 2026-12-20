/*
 * Copyright (C) 2014-2026 Philip Helger (www.helger.com)
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.unittestext;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.style.ESPIThreadSafety;
import com.helger.annotation.style.IsSPIInterface;

/**
 * Test class for class {@link SPITestHelper}.
 *
 * @author Philip Helger
 */
public final class SPITestHelperTest
{
  @IsSPIInterface (threadSafety = ESPIThreadSafety.REQUIRED)
  private interface IRequiredSPI
  {}

  @IsSPIInterface (threadSafety = ESPIThreadSafety.NOT_REQUIRED)
  private interface INotRequiredSPI
  {}

  @IsSPIInterface
  private interface IUnspecifiedSPI
  {}

  private interface INoAnnotationSPI
  {}

  @ThreadSafe
  private static class MockThreadSafe
  {}

  @Immutable
  private static final class MockImmutable
  {}

  @NotThreadSafe
  private static class MockNotThreadSafe
  {}

  private static final class MockUnannotated
  {}

  /** Keeps the contract of the superclass */
  private static final class MockThreadSafeSubclass extends MockThreadSafe
  {}

  /** Keeps the contract of the superclass */
  private static final class MockNotThreadSafeSubclass extends MockNotThreadSafe
  {}

  /** The own annotation wins over the one of the superclass */
  @ThreadSafe
  private static final class MockThreadSafeOfNotThreadSafe extends MockNotThreadSafe
  {}

  @Test
  public void testIsThreadSafetyRequirementFulfilled ()
  {
    assertTrue (SPITestHelper.isThreadSafetyRequirementFulfilled (IRequiredSPI.class, MockThreadSafe.class));
    assertTrue (SPITestHelper.isThreadSafetyRequirementFulfilled (IRequiredSPI.class, MockImmutable.class));
    assertTrue (SPITestHelper.isThreadSafetyRequirementFulfilled (IRequiredSPI.class, MockThreadSafeSubclass.class));
    assertTrue (SPITestHelper.isThreadSafetyRequirementFulfilled (IRequiredSPI.class,
                                                                  MockThreadSafeOfNotThreadSafe.class));
    assertFalse (SPITestHelper.isThreadSafetyRequirementFulfilled (IRequiredSPI.class, MockNotThreadSafe.class));
    assertFalse (SPITestHelper.isThreadSafetyRequirementFulfilled (IRequiredSPI.class,
                                                                   MockNotThreadSafeSubclass.class));
    assertFalse (SPITestHelper.isThreadSafetyRequirementFulfilled (IRequiredSPI.class, MockUnannotated.class));

    // No requirement
    for (final Class <?> aInterface : new Class <?> [] { INotRequiredSPI.class,
                                                         IUnspecifiedSPI.class,
                                                         INoAnnotationSPI.class })
    {
      assertTrue (SPITestHelper.isThreadSafetyRequirementFulfilled (aInterface, MockNotThreadSafe.class));
      assertTrue (SPITestHelper.isThreadSafetyRequirementFulfilled (aInterface, MockUnannotated.class));
    }
  }
}
