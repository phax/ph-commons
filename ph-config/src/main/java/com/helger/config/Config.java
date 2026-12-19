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
package com.helger.config;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.misc.ChangeNextMajorRelease;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.string.StringHelper;
import com.helger.base.string.StringImplode;
import com.helger.base.text.TextVariableHelper;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.collection.commons.CommonsLinkedHashSet;
import com.helger.collection.commons.ICommonsOrderedSet;
import com.helger.config.source.IConfigurationSource;
import com.helger.config.source.MultiConfigurationValueProvider;
import com.helger.config.value.ConfiguredValue;
import com.helger.config.value.IConfigurationValueProvider;
import com.helger.config.value.IConfigurationValueProviderWithPriorityCallback;

/**
 * Default implementation of {@link IConfig}. It is recommended to use {@link ConfigFactory} for
 * accessing {@link IConfig} objects.
 *
 * @author Philip Helger
 */
@ChangeNextMajorRelease ("Setters return IMPLTYPE via IGenericImplTrait, so that chaining works in subclasses")
@NotThreadSafe
public class Config implements IConfig
{
  /**
   * For backwards compatibility reason, variable replacement is enabled by default since v11.0.2.
   */
  public static final boolean DEFAULT_REPLACE_VARIABLES = true;
  /**
   * By default the usage of variable default is allowed. Since 11.1.11
   */
  public static final boolean DEFAULT_USE_VARIABLE_DEFAULT_VALUES = true;
  public static final UnaryOperator <String> DEFAULT_UNRESOLVED_VARIABLE_PROVIDER = x -> "unresolved-var(" + x + ")";

  private static final Logger LOGGER = LoggerFactory.getLogger (Config.class);

  private final IConfigurationValueProvider m_aValueProvider;
  private BiConsumer <String, ConfiguredValue> m_aKeyFoundConsumer;
  private Consumer <String> m_aKeyNotFoundConsumer;
  private boolean m_bReplaceVariables = DEFAULT_REPLACE_VARIABLES;
  private boolean m_bUseVariableDefaultValues = DEFAULT_USE_VARIABLE_DEFAULT_VALUES;
  private UnaryOperator <String> m_aUnresolvedVariableProvider = DEFAULT_UNRESOLVED_VARIABLE_PROVIDER;

  /**
   * Constructor
   *
   * @param aValueProvider
   *        The main configuration value provider. May not be <code>null</code>.
   */
  public Config (@NonNull final IConfigurationValueProvider aValueProvider)
  {
    ValueEnforcer.notNull (aValueProvider, "ValueProvider");
    m_aValueProvider = aValueProvider;
  }

  /**
   * @return The configuration value provider as provided in the constructor. Never
   *         <code>null</code>.
   */
  @NonNull
  public final IConfigurationValueProvider getConfigurationValueProvider ()
  {
    return m_aValueProvider;
  }

  /**
   * @return The callback to be invoked if a configuration value was found. May be
   *         <code>null</code>.
   */
  @Nullable
  public final BiConsumer <String, ConfiguredValue> getFoundKeyConsumer ()
  {
    return m_aKeyFoundConsumer;
  }

  /**
   * @param aKeyFoundConsumer
   *        The callback to be invoked if a configuration value was found. The parameters are key
   *        and value. May be <code>null</code>.
   * @return this for chaining
   * @since 9.4.5
   */
  @Nullable
  public final Config setFoundKeyConsumer (@Nullable final BiConsumer <String, ConfiguredValue> aKeyFoundConsumer)
  {
    m_aKeyFoundConsumer = aKeyFoundConsumer;
    return this;
  }

  /**
   * @return The callback to be invoked if a configuration value was <b>not</b> found. May be
   *         <code>null</code>.
   */
  @Nullable
  public final Consumer <String> getKeyNotFoundConsumer ()
  {
    return m_aKeyNotFoundConsumer;
  }

  /**
   * @param aKeyNotFoundConsumer
   *        The callback to be invoked if a configuration value was <b>not</b> found. The parameter
   *        is the key. May be <code>null</code>.
   * @return this for chaining
   * @since 9.4.5
   */
  @Nullable
  public final Config setKeyNotFoundConsumer (@Nullable final Consumer <String> aKeyNotFoundConsumer)
  {
    m_aKeyNotFoundConsumer = aKeyNotFoundConsumer;
    return this;
  }

  /**
   * @return <code>true</code> if variables in configuration properties should be replaced,
   *         <code>false</code> if not. The default value is {@value #DEFAULT_REPLACE_VARIABLES}.
   * @since 10.2.0
   */
  public final boolean isReplaceVariables ()
  {
    return m_bReplaceVariables;
  }

  /**
   * Enable or disable the replacement of variables in configuration values.
   *
   * @param bReplaceVariables
   *        <code>true</code> to enable replacement, <code>false</code> to disable it.
   * @return this for chaining
   * @since 10.2.0
   */
  @NonNull
  public final Config setReplaceVariables (final boolean bReplaceVariables)
  {
    m_bReplaceVariables = bReplaceVariables;
    return this;
  }

  /**
   * @return <code>true</code> if variables are allowed to have default values in the form
   *         <code>${variable:default}</code>, <code>false</code> if not. The default value is
   *         {@value #DEFAULT_USE_VARIABLE_DEFAULT_VALUES}.
   * @since 11.1.1
   */
  public final boolean isUseVariableDefaultValues ()
  {
    return m_bUseVariableDefaultValues;
  }

  /**
   * Enable or disable the usage of default values in variables of configuration values.
   *
   * @param bUseVariableDefaultValues
   *        <code>true</code> to allow the usage, <code>false</code> to disable it.
   * @return this for chaining
   * @since 11.1.1
   */
  @NonNull
  public final Config setUseVariableDefaultValues (final boolean bUseVariableDefaultValues)
  {
    m_bUseVariableDefaultValues = bUseVariableDefaultValues;
    return this;
  }

  /**
   * @return The unresolved variable provider to be used. Never <code>null</code>.
   */
  @NonNull
  public final UnaryOperator <String> getUnresolvedVariableProvider ()
  {
    return m_aUnresolvedVariableProvider;
  }

  /**
   * Set the handler to be invoked when a variable could not be resolved.
   *
   * @param aUnresolvedVariableProvider
   *        The unresolved variable provider to be used. May not be <code>null</code>.
   * @return this for chaining
   * @since 10.2.0
   */
  @NonNull
  public final Config setUnresolvedVariableProvider (@NonNull final UnaryOperator <String> aUnresolvedVariableProvider)
  {
    ValueEnforcer.notNull (aUnresolvedVariableProvider, "UnresolvedVariableProvider");
    m_aUnresolvedVariableProvider = aUnresolvedVariableProvider;
    return this;
  }

  /**
   * {@inheritDoc}<br>
   * Since 12.9.2 a warning is logged once per key if the key is not valid according to
   * {@link ConfigKeyHelper#isValidKey(String)}.
   */
  @ChangeNextMajorRelease ("Reject invalid configuration keys")
  public boolean containsConfiguredValue (@Nullable final String sKey)
  {
    if (StringHelper.isEmpty (sKey))
      return false;

    ConfigKeyHelper.warnOnceOnInvalidKey (sKey, "looked up");
    return m_aValueProvider.containsConfigurationValue (sKey);
  }

  /**
   * {@inheritDoc}<br>
   * Since 12.9.2 a warning is logged once per key if the key is not valid according to
   * {@link ConfigKeyHelper#isValidKey(String)} or if the value is longer than
   * {@link ConfigKeyHelper#VALUE_MAX_LENGTH} characters.
   */
  @Nullable
  @ChangeNextMajorRelease ("Reject invalid configuration keys and ignore too long values")
  public ConfiguredValue getConfiguredValue (@Nullable final String sKey)
  {
    // Resolve value
    final ConfiguredValue ret;
    if (StringHelper.isEmpty (sKey))
      ret = null;
    else
    {
      ConfigKeyHelper.warnOnceOnInvalidKey (sKey, "looked up");
      ret = m_aValueProvider.getConfigurationValue (sKey);
      if (ret != null)
        ConfigKeyHelper.warnOnceOnTooLongValue (sKey, ret.getValue (), "looked up");
    }

    // Call consumers if configured
    if (ret != null)
    {
      if (m_aKeyFoundConsumer != null)
        m_aKeyFoundConsumer.accept (sKey, ret);
    }
    else
    {
      if (m_aKeyNotFoundConsumer != null)
        m_aKeyNotFoundConsumer.accept (sKey);
    }
    return ret;
  }

  @NonNull
  @Nonempty
  private String _getWithVariablesReplacedRecursive (@NonNull @Nonempty final String sConfiguredValue,
                                                     @NonNull final ICommonsOrderedSet <String> aUsedVarContainer)
  {
    final UnaryOperator <String> aVarProvider = sVarDecl -> {
      final String sVarName;
      final String sVarDefaultValue;
      if (m_bUseVariableDefaultValues)
      {
        // Default values are allowed
        final int nColonIdx = sVarDecl.indexOf (':');
        sVarName = nColonIdx < 0 ? sVarDecl : sVarDecl.substring (0, nColonIdx);
        sVarDefaultValue = nColonIdx < 0 ? null : sVarDecl.substring (nColonIdx + 1);
      }
      else
      {
        // Default values are disabled
        sVarName = sVarDecl;
        sVarDefaultValue = null;
      }

      if (!aUsedVarContainer.add (sVarName))
      {
        // Variable is used more then once
        throw new IllegalStateException ("Found a variable cyclic dependency: " +
                                         StringImplode.imploder ()
                                                      .source (aUsedVarContainer, y -> '"' + y + '"')
                                                      .separator (" -> ")
                                                      .build () +
                                         " -> \"" +
                                         sVarName +
                                         '"');
      }
      // First time usage of variable name
      final ConfiguredValue aCV = getConfiguredValue (sVarName);
      String sNestedConfiguredValue;
      if (aCV == null)
      {
        // Failed to resolve variable
        if (LOGGER.isDebugEnabled ())
          LOGGER.debug ("Failed to resolve configuration variable '" + sVarName + "'");

        if (sVarDefaultValue == null)
        {
          // No default value provided
          return m_aUnresolvedVariableProvider.apply (sVarName);
        }
        // Default value might be an empty string
        sNestedConfiguredValue = sVarDefaultValue;
      }
      else
      {
        // We take the configured value
        sNestedConfiguredValue = aCV.getValue ();
      }
      final String sStr = sNestedConfiguredValue;
      if (StringHelper.isNotEmpty (sStr))
      {
        // Recursive call to replace variables in the resolved configuration
        // value
        sNestedConfiguredValue = _getWithVariablesReplacedRecursive (sNestedConfiguredValue, aUsedVarContainer);
      }
      // Remove the variable again, because resolution worked so far
      aUsedVarContainer.remove (sVarName);

      return sNestedConfiguredValue;
    };

    // Main replacement with
    return TextVariableHelper.getWithReplacedVariables (sConfiguredValue, aVarProvider);
  }

  @Nullable
  public String getValue (@Nullable final ConfiguredValue aCV)
  {
    if (aCV == null)
      return null;

    String sConfiguredValue = aCV.getValue ();
    if (m_bReplaceVariables && StringHelper.isNotEmpty (sConfiguredValue))
    {
      // Replace variables
      if (LOGGER.isTraceEnabled ())
        LOGGER.trace ("Resolving variables in configuration value '" + sConfiguredValue + "'");

      try
      {
        sConfiguredValue = _getWithVariablesReplacedRecursive (sConfiguredValue, new CommonsLinkedHashSet <> ());
      }
      catch (final IllegalStateException ex)
      {
        // Handle exception only on top-level
        LOGGER.error ("Failed to replace variables in configuration value '" +
                      sConfiguredValue +
                      "': " +
                      ex.getMessage ());
      }
    }
    return sConfiguredValue;
  }

  /** {@inheritDoc} */
  @Nullable
  public String getValue (@Nullable final String sKey)
  {
    final ConfiguredValue aCV = getConfiguredValue (sKey);
    if (aCV == null)
      return null;

    return getValue (aCV);
  }

  private static void _forEachConfigurationValueProviderRecursive (@NonNull final IConfigurationValueProvider aValueProvider,
                                                                   final int nParentPriority,
                                                                   @NonNull final IConfigurationValueProviderWithPriorityCallback aCallback)
  {
    if (aValueProvider instanceof final MultiConfigurationValueProvider aMulti)
    {
      // Descend recursively
      aMulti.forEachConfigurationValueProvider ((cvp, prio) -> _forEachConfigurationValueProviderRecursive (cvp,
                                                                                                            prio,
                                                                                                            aCallback));
    }
    else
    {
      // By default no priority
      int nPriority = nParentPriority;
      if (nPriority < 0 && aValueProvider instanceof final IConfigurationSource aSource)
      {
        // Top-level configuration source
        nPriority = aSource.getPriority ();
      }
      aCallback.onConfigurationValueProvider (aValueProvider, nPriority);
    }
  }

  /**
   * Iterate over all configuration value providers recursively, expanding any
   * {@link MultiConfigurationValueProvider} instances.
   *
   * @param aValueProvider
   *        The value provider to iterate. May not be <code>null</code>.
   * @param aCallback
   *        The callback to invoke for each leaf configuration value provider. May not be
   *        <code>null</code>.
   */
  public static void forEachConfigurationValueProviderRecursive (@NonNull final IConfigurationValueProvider aValueProvider,
                                                                 @NonNull final IConfigurationValueProviderWithPriorityCallback aCallback)
  {
    ValueEnforcer.notNull (aValueProvider, "ValueProvider");
    ValueEnforcer.notNull (aCallback, "Callback");
    _forEachConfigurationValueProviderRecursive (aValueProvider, -1, aCallback);
  }

  /**
   * Iterate over all configuration value providers of this config instance recursively.
   *
   * @param aCallback
   *        The callback to invoke for each leaf configuration value provider. May not be
   *        <code>null</code>.
   */
  public void forEachConfigurationValueProvider (@NonNull final IConfigurationValueProviderWithPriorityCallback aCallback)
  {
    ValueEnforcer.notNull (aCallback, "Callback");
    forEachConfigurationValueProviderRecursive (m_aValueProvider, aCallback);
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("ValueProvider", m_aValueProvider)
                                       .append ("KeyFoundConsumer", m_aKeyFoundConsumer)
                                       .append ("KeyNotFoundConsumer", m_aKeyNotFoundConsumer)
                                       .append ("ReplaceVariables", m_bReplaceVariables)
                                       .append ("UseVariableDefaultValues", m_bUseVariableDefaultValues)
                                       .append ("UnresolvedVariableProvider", m_aUnresolvedVariableProvider)
                                       .getToString ();
  }

  /**
   * Factory method to create a new {@link Config} instance.
   *
   * @param aCVP
   *        The configuration value provider to use. May not be <code>null</code>.
   * @return A new {@link Config} instance. Never <code>null</code>.
   */
  @NonNull
  public static Config create (@NonNull final IConfigurationValueProvider aCVP)
  {
    return new Config (aCVP);
  }
}
