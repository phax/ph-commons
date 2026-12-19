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
package com.helger.commons.lang.proxy;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.lang.reflect.Proxy;
import java.util.function.Function;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.reflection.GenericReflection;
import com.helger.base.string.StringHex;

/**
 * An {@link InvocationHandler} that logs all method invocations on a proxied object, including
 * parameters and return values. Can optionally wrap return values in logging proxies as well.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class LoggingInvocationHandler implements InvocationHandler
{
  public static final boolean DEFAULT_PROXY_RETURN_VALUES = true;
  private static final Logger LOGGER = LoggerFactory.getLogger (LoggingInvocationHandler.class);

  private final Object m_aActualTarget;
  private final String m_sLogPrefix;
  private boolean m_bProxyReturnValues = DEFAULT_PROXY_RETURN_VALUES;

  /**
   * Constructor.
   *
   * @param aActualTarget
   *        The actual target object to delegate method calls to. May not be <code>null</code>.
   */
  public LoggingInvocationHandler (@NonNull final Object aActualTarget)
  {
    m_aActualTarget = aActualTarget;
    // Calculate only once
    m_sLogPrefix = "[@" + StringHex.getHexStringLeadingZero (System.identityHashCode (aActualTarget), 8) + "] ";
  }

  /**
   * @return <code>true</code> if return values are returned as proxied object (the default) or
   *         <code>false</code> if the proxied return values are returned "as-is".
   */
  public boolean isProxyReturnValues ()
  {
    return m_bProxyReturnValues;
  }

  /**
   * @param bProxyReturnValues
   *        <code>true</code> to enable automatic proxying of return values (if the declared return
   *        type is an interface; activated by default) or <code>false</code> to disable this
   *        feature.
   * @return this for chaining
   */
  @NonNull
  public LoggingInvocationHandler setProxyReturnValues (final boolean bProxyReturnValues)
  {
    m_bProxyReturnValues = bProxyReturnValues;
    return this;
  }

  @NonNull
  private static String _getParameters (final Parameter @Nullable [] aParams, final Object @Nullable [] aArgs)
  {
    final StringBuilder aSB = new StringBuilder ();
    if (aParams != null)
    {
      final int nCount = aParams.length;
      for (int i = 0; i < nCount; ++i)
      {
        final Parameter aParam = aParams[i];
        final Object aArg = aArgs[i];
        if (aSB.length () > 0)
          aSB.append (", ");
        aSB.append (aParam.getType ().getSimpleName ())
           .append (' ')
           .append (aParam.getName ())
           .append (" = ")
           .append (aArg);
      }
    }
    return aSB.toString ();
  }

  /**
   * {@inheritDoc} Logs the method invocation including parameters, invokes the actual target
   * method, and logs the return value. If {@link #isProxyReturnValues()} is <code>true</code> and
   * the return type is an interface, the return value is wrapped in a logging proxy as well.
   */
  @Nullable
  public Object invoke (@NonNull final Object aProxy,
                        @NonNull final Method aMethod,
                        final Object @Nullable [] aArgs) throws Throwable
  {
    final Class <?> aReturnType = aMethod.getReturnType ();
    final String sMethod = m_sLogPrefix +
                           aReturnType.getSimpleName () +
                           " " +
                           m_aActualTarget.getClass ().getSimpleName () +
                           "." +
                           aMethod.getName () +
                           " (" +
                           _getParameters (aMethod.getParameters (), aArgs) +
                           ")";
    LOGGER.info (sMethod + " - invoke");
    final Object ret;
    try
    {
      ret = aMethod.invoke (m_aActualTarget, aArgs);
    }
    catch (final InvocationTargetException ex)
    {
      // Reflection wraps everything thrown by the target method. Rethrow the original exception, so
      // that the proxy behaves like the target itself - otherwise the caller would receive an
      // UndeclaredThrowableException wrapping the InvocationTargetException
      final Throwable aCause = ex.getCause ();
      LOGGER.info (sMethod + " - exception " + aCause);
      throw aCause;
    }

    if (aReturnType == Void.TYPE)
    {
      LOGGER.info (sMethod + " - return");
      return null;
    }
    if (ret == null)
    {
      LOGGER.info (sMethod + " - return null");
      return null;
    }
    LOGGER.info (sMethod + " - return " + ret);
    if (m_bProxyReturnValues && aReturnType.isInterface ())
    {
      // Proxy result type only if it is an interface
      return proxying (aReturnType, ret);
    }
    return ret;
  }

  /**
   * Create a logging proxy for the given interface and target object, using the default
   * {@link LoggingInvocationHandler}.
   *
   * @param <T>
   *        The interface type.
   * @param aInterfaceClass
   *        The interface class to proxy. May not be <code>null</code>.
   * @param aActualTarget
   *        The actual target object to delegate method calls to. May not be <code>null</code>.
   * @return A proxy instance that logs all method invocations. Never <code>null</code>.
   */
  @NonNull
  public static <T> T proxying (@NonNull final Class <? extends T> aInterfaceClass, @NonNull final T aActualTarget)
  {
    return proxying (aInterfaceClass, aActualTarget, LoggingInvocationHandler::new);
  }

  /**
   * Create a logging proxy for the given interface and target object, using a custom
   * {@link InvocationHandler} factory.
   *
   * @param <T>
   *        The interface type.
   * @param aInterfaceClass
   *        The interface class to proxy. Must be an interface. May not be <code>null</code>.
   * @param aActualTarget
   *        The actual target object to delegate method calls to. May not be <code>null</code>.
   * @param aFactory
   *        The factory function that creates an {@link InvocationHandler} from the target object.
   *        May not be <code>null</code>.
   * @return A proxy instance that delegates to the provided invocation handler. Never
   *         <code>null</code>.
   */
  @NonNull
  public static <T> T proxying (@NonNull final Class <? extends T> aInterfaceClass,
                                @NonNull final T aActualTarget,
                                @NonNull final Function <? super T, ? extends InvocationHandler> aFactory)
  {
    ValueEnforcer.isTrue (aInterfaceClass.isInterface (), "Only interface classes can be proxied!");
    final Object ret = Proxy.newProxyInstance (aInterfaceClass.getClassLoader (),
                                               new Class <?> [] { aInterfaceClass },
                                               aFactory.apply (aActualTarget));
    return GenericReflection.uncheckedCast (ret);
  }
}
