/*
 * Original copyright partially by Apache Software Foundation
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

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The class to which this annotation is applied is thread-safe. This means that no sequences of
 * accesses (reads and writes to public fields, calls to public methods) may put the object into an
 * invalid state, regardless of the interleaving of those actions by the runtime, and without
 * requiring any additional synchronization or coordination on the part of the caller.
 * <p>
 * Since 12.9.5 the annotation has runtime retention, so that it can be checked via reflection
 * (e.g. by the SPI test helper of ph-unittest-support-ext).
 *
 * @author Findbugs JSR 305
 * @since 12.0.0 in this package
 * @see NotThreadSafe
 */
@Documented
@Target (ElementType.TYPE)
@Retention (RetentionPolicy.RUNTIME)
public @interface ThreadSafe
{
  /**
   * @return developer comment to explain how the class achieves thread-safety, e.g. which lock
   *         guards which state. May be empty.
   * @since 12.9.4
   */
  String value() default "";
}
