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

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.style.ESPIThreadSafety;
import com.helger.annotation.style.IsSPIImplementation;
import com.helger.annotation.style.IsSPIInterface;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.nonblocking.NonBlockingBufferedReader;
import com.helger.base.io.stream.StreamHelper;
import com.helger.base.lang.clazz.ClassHelper;
import com.helger.base.string.StringHelper;
import com.helger.collection.commons.CommonsTreeMap;
import com.helger.collection.commons.CommonsTreeSet;
import com.helger.collection.commons.ICommonsSortedMap;
import com.helger.collection.commons.ICommonsSortedSet;
import com.helger.io.file.FileHelper;
import com.helger.io.file.FileSystemIterator;

/**
 * Helper class for testing SPI (Service Provider Interface) configurations, verifying that all
 * declared service files reference valid and correctly annotated implementation classes.
 *
 * @author Philip Helger
 */
@Immutable
public final class SPITestHelper
{
  /** Project relative path to test SPI directory */
  public static final String TEST_SERVICES = "src/test/resources/META-INF/services";
  /** Project relative path to main SPI directory */
  public static final String MAIN_SERVICES = "src/main/resources/META-INF/services";

  private static final Logger LOGGER = LoggerFactory.getLogger (SPITestHelper.class);

  private SPITestHelper ()
  {}

  /**
   * Defines the strictness mode for SPI testing.
   *
   * @author Philip Helger
   */
  public enum EMode
  {
    STRICT,
    IGNORE_ERRORS,
    NO_RESOLVE;

    /**
     * @return <code>true</code> if this mode is {@link #STRICT}, <code>false</code> otherwise.
     */
    public boolean isStrict ()
    {
      return this == STRICT;
    }

    /**
     * @return <code>true</code> if this mode resolves SPI implementations, <code>false</code>
     *         otherwise.
     */
    public boolean isResolve ()
    {
      return this != NO_RESOLVE;
    }
  }

  /**
   * Check if an SPI implementation fulfils the thread-safety requirement of its SPI interface
   * ({@link IsSPIInterface#threadSafety()}). If the interface requires thread-safe implementations,
   * the implementation class or its nearest superclass with a thread-safety annotation must be
   * annotated {@link ThreadSafe} or {@link Immutable}. A subclass without an own annotation keeps
   * the contract of its superclass.
   *
   * @param aInterfaceClass
   *        The SPI interface. May not be <code>null</code>.
   * @param aImplClass
   *        The SPI implementation class. May not be <code>null</code>.
   * @return <code>true</code> if the requirement is fulfilled or the interface has no requirement,
   *         <code>false</code> if the interface requires thread-safe implementations and the
   *         implementation is not declared thread-safe.
   * @since 12.9.5
   */
  public static boolean isThreadSafetyRequirementFulfilled (@NonNull final Class <?> aInterfaceClass,
                                                            @NonNull final Class <?> aImplClass)
  {
    ValueEnforcer.notNull (aInterfaceClass, "InterfaceClass");
    ValueEnforcer.notNull (aImplClass, "ImplClass");

    final IsSPIInterface aSPIInterface = aInterfaceClass.getAnnotation (IsSPIInterface.class);
    if (aSPIInterface == null || aSPIInterface.threadSafety () != ESPIThreadSafety.REQUIRED)
      return true;

    // The nearest class with a thread-safety annotation decides
    Class <?> aClass = aImplClass;
    while (aClass != null && aClass != Object.class)
    {
      if (aClass.getAnnotation (ThreadSafe.class) != null || aClass.getAnnotation (Immutable.class) != null)
        return true;
      if (aClass.getAnnotation (NotThreadSafe.class) != null)
        return false;
      aClass = aClass.getSuperclass ();
    }
    return false;
  }

  /**
   * Test if all SPI configurations and implementations are correctly configured.
   *
   * @param sBaseDir
   *        Base directory. May not be <code>null</code>.
   * @param eMode
   *        Validation mode. May not be <code>null</code>.
   * @return A map from interface to all found implementations in the order of appearance.
   * @throws IOException
   *         In case of read error
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsSortedMap <String, ICommonsSortedSet <String>> testIfAllSPIImplementationsAreValid (@NonNull final String sBaseDir,
                                                                                                            @NonNull final EMode eMode) throws IOException
  {
    ValueEnforcer.notNull (sBaseDir, "BaseDir");
    ValueEnforcer.notNull (eMode, "Mode");

    final boolean bDoResolve = eMode.isResolve ();
    final ClassLoader aCL = StackWalker.getInstance (StackWalker.Option.RETAIN_CLASS_REFERENCE)
                                       .getCallerClass ()
                                       .getClassLoader ();
    final ICommonsSortedMap <String, ICommonsSortedSet <String>> aAllImplementations = new CommonsTreeMap <> ();
    final File aBaseDir = new File (sBaseDir);
    if (aBaseDir.exists () && aBaseDir.isDirectory ())
      for (final File aFile : new FileSystemIterator (sBaseDir))
        if (aFile.isFile ())
        {
          if (bDoResolve)
            LOGGER.info ("Checking SPI file " + aFile.getAbsolutePath ());
          final String sInterfaceClassName = aFile.getName ();

          // Check if interface exists
          Class <?> aInterfaceClass = null;
          if (bDoResolve)
            try
            {
              aInterfaceClass = aCL.loadClass (sInterfaceClassName);
              if (sInterfaceClassName.startsWith ("com.helger.") &&
                  aInterfaceClass.getAnnotation (IsSPIInterface.class) == null)
                LOGGER.warn (aInterfaceClass + " should have the @IsSPIInterface annotation");
            }
            catch (final Exception ex)
            {
              final String sMsg = "No interface representing " +
                                  sInterfaceClassName +
                                  " exists: " +
                                  ClassHelper.getClassLocalName (ex) +
                                  " - " +
                                  ex.getMessage ();
              LOGGER.warn (sMsg);
              if (eMode.isStrict ())
                throw new IllegalStateException (sMsg);
            }

          // Check content - must be UTF8
          try (final NonBlockingBufferedReader aReader = new NonBlockingBufferedReader (StreamHelper.createReader (FileHelper.getInputStream (aFile),
                                                                                                                   StandardCharsets.UTF_8)))
          {
            int nCount = 0;
            String sLine;
            while ((sLine = aReader.readLine ()) != null)
            {
              final String sImplClassName = StringHelper.trim (sLine);
              if (StringHelper.isNotEmpty (sImplClassName))
              {
                // Resolve class
                if (bDoResolve)
                {
                  try
                  {
                    final Class <?> aImplClass = aCL.loadClass (sImplClassName);
                    if (aImplClass.getAnnotation (IsSPIImplementation.class) == null)
                      LOGGER.warn (aImplClass + " should have the @IsSPIImplementation annotation");
                    if (aInterfaceClass != null && !isThreadSafetyRequirementFulfilled (aInterfaceClass, aImplClass))
                      LOGGER.warn (aImplClass +
                                   " should have the @ThreadSafe or @Immutable annotation, because " +
                                   aInterfaceClass +
                                   " requires thread-safe implementations");
                    ++nCount;
                    aAllImplementations.computeIfAbsent (sInterfaceClassName, x -> new CommonsTreeSet <> ())
                                       .add (sImplClassName);
                  }
                  catch (final Exception ex)
                  {
                    // Ensure the path name of the currently checked file is
                    // contained in the exception text!
                    LOGGER.warn ("  Error checking content: " + ex.getMessage ());
                    if (eMode.isStrict ())
                      throw new IllegalStateException ("Error checking SPI file " + aFile.getAbsolutePath (), ex);
                  }
                }
                else
                {
                  ++nCount;
                  aAllImplementations.computeIfAbsent (sInterfaceClassName, x -> new CommonsTreeSet <> ())
                                     .add (sImplClassName);
                }
              }
            }
            if (bDoResolve)
            {
              if (nCount == 0)
                LOGGER.warn ("  Contains no single valid implementation!");
              else
                LOGGER.info ("  All implementations (" + nCount + ") are valid!");
            }
          }
        }
    return aAllImplementations;
  }

  /**
   * Test if all main SPI implementations (in {@value #MAIN_SERVICES}) are valid.
   *
   * @param bContinueOnError
   *        <code>true</code> to continue on error, <code>false</code> to fail strictly.
   * @return A map from interface to all found implementations. Never <code>null</code>.
   * @throws IOException
   *         In case of read error
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsSortedMap <String, ICommonsSortedSet <String>> testIfAllMainSPIImplementationsAreValid (final boolean bContinueOnError) throws IOException
  {
    return testIfAllSPIImplementationsAreValid (MAIN_SERVICES, bContinueOnError ? EMode.IGNORE_ERRORS : EMode.STRICT);
  }

  /**
   * Test if all test SPI implementations (in {@value #TEST_SERVICES}) are valid.
   *
   * @param bContinueOnError
   *        <code>true</code> to continue on error, <code>false</code> to fail strictly.
   * @return A map from interface to all found implementations. Never <code>null</code>.
   * @throws IOException
   *         In case of read error
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsSortedMap <String, ICommonsSortedSet <String>> testIfAllTestSPIImplementationsAreValid (final boolean bContinueOnError) throws IOException
  {
    return testIfAllSPIImplementationsAreValid (TEST_SERVICES, bContinueOnError ? EMode.IGNORE_ERRORS : EMode.STRICT);
  }

  /**
   * Test if all main and test SPI implementations are valid.
   *
   * @param bContinueOnError
   *        <code>true</code> to continue on error, <code>false</code> to fail strictly.
   * @return A map from interface to all found implementations. Never <code>null</code>.
   * @throws IOException
   *         In case of read error
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsSortedMap <String, ICommonsSortedSet <String>> testIfAllSPIImplementationsAreValid (final boolean bContinueOnError) throws IOException
  {
    final ICommonsSortedMap <String, ICommonsSortedSet <String>> aAllImplementations = testIfAllMainSPIImplementationsAreValid (bContinueOnError);
    aAllImplementations.putAll (testIfAllTestSPIImplementationsAreValid (bContinueOnError));
    return aAllImplementations;
  }

  /**
   * Test if all main and test SPI implementations are valid, using strict mode.
   *
   * @return A map from interface to all found implementations. Never <code>null</code>.
   * @throws IOException
   *         In case of read error
   */
  @NonNull
  @ReturnsMutableCopy
  public static ICommonsSortedMap <String, ICommonsSortedSet <String>> testIfAllSPIImplementationsAreValid () throws IOException
  {
    return testIfAllSPIImplementationsAreValid (false);
  }
}
