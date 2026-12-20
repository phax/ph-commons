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
 * The class to which this annotation is applied is not thread-safe. This annotation primarily
 * exists for clarifying the non-thread-safety of a class that might otherwise be assumed to be
 * thread-safe, despite the fact that it is a bad idea to assume a class is thread-safe without good
 * reason.
 * <p>
 * Since 12.9.5 the annotation has runtime retention, so that it can be checked via reflection
 * (e.g. by the SPI test helper of ph-unittest-support-ext).
 *
 * @author Findbugs JSR 305
 * @since 12.0.0 in this package
 * @see ThreadSafe
 */
@Documented
@Target (ElementType.TYPE)
@Retention (RetentionPolicy.RUNTIME)
public @interface NotThreadSafe
{
  /**
   * @return developer comment to explain why the class is not thread-safe, e.g. a class with only
   *         final fields that hands out mutable objects. May be empty.
   * @since 12.9.4
   */
  String value() default "";
}
