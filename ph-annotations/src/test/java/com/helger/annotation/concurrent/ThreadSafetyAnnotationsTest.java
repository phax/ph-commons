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
package com.helger.annotation.concurrent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/**
 * Test class for the classes {@link Immutable}, {@link ThreadSafe} and {@link NotThreadSafe}. They
 * have runtime retention since 12.9.5.
 *
 * @author Philip Helger
 */
public final class ThreadSafetyAnnotationsTest
{
  @Immutable
  private static final class MockImmutable
  {}

  @ThreadSafe ("guarded by a lock")
  private static final class MockThreadSafe
  {}

  @NotThreadSafe ("hands out mutable state")
  private static final class MockNotThreadSafe
  {}

  @Test
  public void testRuntimeRetention ()
  {
    final Immutable aImmutable = MockImmutable.class.getAnnotation (Immutable.class);
    assertNotNull (aImmutable);
    assertEquals ("", aImmutable.value ());
    assertNull (MockImmutable.class.getAnnotation (ThreadSafe.class));

    final ThreadSafe aThreadSafe = MockThreadSafe.class.getAnnotation (ThreadSafe.class);
    assertNotNull (aThreadSafe);
    assertEquals ("guarded by a lock", aThreadSafe.value ());

    final NotThreadSafe aNotThreadSafe = MockNotThreadSafe.class.getAnnotation (NotThreadSafe.class);
    assertNotNull (aNotThreadSafe);
    assertEquals ("hands out mutable state", aNotThreadSafe.value ());
  }
}
