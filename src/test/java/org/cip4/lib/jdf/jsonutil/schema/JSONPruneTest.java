/*
 * The CIP4 Software License, Version 1.0
 *
 *
 * Copyright (c) 2001-2025 The International Cooperation for the Integration of Processes in Prepress, Press and Postpress (CIP4). All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice, this list of conditions and the following disclaimer in the documentation and/or other materials provided with the
 * distribution.
 *
 * 3. The end-user documentation included with the redistribution, if any, must include the following acknowledgment: "This product includes software developed by the The International Cooperation for
 * the Integration of Processes in Prepress, Press and Postpress (www.cip4.org)" Alternately, this acknowledgment may appear in the software itself, if and wherever such third-party acknowledgments
 * normally appear.
 *
 * 4. The names "CIP4" and "The International Cooperation for the Integration of Processes in Prepress, Press and Postpress" must not be used to endorse or promote products derived from this software
 * without prior written permission. For written permission, please contact info@cip4.org.
 *
 * 5. Products derived from this software may not be called "CIP4", nor may "CIP4" appear in their name, without prior written permission of the CIP4 organization
 *
 * Usage of this software in commercial products is subject to restrictions. For details please consult info@cip4.org.
 *
 * THIS SOFTWARE IS PROVIDED ``AS IS'' AND ANY EXPRESSED OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE INTERNATIONAL COOPERATION FOR THE INTEGRATION OF PROCESSES IN PREPRESS, PRESS AND POSTPRESS OR ITS CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY
 * OF SUCH DAMAGE. ====================================================================
 *
 * This software consists of voluntary contributions made by many individuals on behalf of the The International Cooperation for the Integration of Processes in Prepress, Press and Postpress and was
 * originally based on software copyright (c) 1999-2001, Heidelberger Druckmaschinen AG copyright (c) 1999-2001, Agfa-Gevaert N.V.
 *
 * For more information on The International Cooperation for the Integration of Processes in Prepress, Press and Postpress , please see <http://www.cip4.org/>.
 *
 *
 */
package org.cip4.lib.jdf.jsonutil.schema;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.cip4.jdflib.core.AttributeName;
import org.cip4.jdflib.core.ElementName;
import org.cip4.jdflib.extensions.XJDFConstants;
import org.cip4.jdflib.resource.JDFResource.EnumPartIDKey;
import org.cip4.jdflib.util.ContainerUtil;
import org.cip4.jdflib.util.FileUtil;
import org.cip4.lib.jdf.jsonutil.JSONObjHelper;
import org.cip4.lib.jdf.jsonutil.JSONTestCaseBase;
import org.cip4.lib.jdf.jsonutil.JSONWriter.eJSONCase;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import com.networknt.schema.Error;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class JSONPruneTest extends JSONTestCaseBase
{

	@Test
	void testJSONSchemaPrune() throws URISyntaxException, IOException
	{
		final JSONSchemaPrune up = getUpdater();
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/xjdf.json"));
	}

	@Test
	void testToString() throws URISyntaxException
	{
		final File f = new File(sm_dirTestData + "schema/Version_2_3/xjdf.json");
		assertTrue(f.canRead());
		final JSONSchemaPrune up = new JSONSchemaPrune(f);
		final String stringValue = up.toString();
		assertNotNull(stringValue);
		assertTrue(stringValue.startsWith("JSONSchemaPrune ["));
	}

	@Test
	void testGetSchemaParent() throws IOException
	{
		final JSONSchemaUpdate up = getUpdater();
		assertNull(up.getSchemaParent(null));
		assertNull(up.getSchemaParent(new JSONObjHelper()));
	}

	@Test
	void testJSONSchemaUpdateXJDF() throws URISyntaxException, IOException
	{
		final JSONSchemaPrune up = getUpdater();
		up.addPruneRoot("XJDF");
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/xjdfonly.json"));
	}

	@Test
	void testJSONSchemaUpdateProduct() throws URISyntaxException, IOException
	{
		final JSONSchemaPrune up = getUpdater();
		up.addPruneRoot("ProductList");
		up.addPruneMore(XJDFConstants.ResourceSet);
		up.addPruneMore(XJDFConstants.XJMF);
		up.addPruneMore(ElementName.AUDITPOOL);
		up.addSingleResource("fnarf");
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/productonly.json"));

	}

	@Test
	void testJSONSchemaUpdateXJMF() throws URISyntaxException, IOException
	{
		final JSONSchemaPrune up = getUpdater();
		up.addPruneRoot("XJMF");
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/xjmfonly.json"));
	}

	@Test
	void testJSONSchemaUpdateXJMFSignalNotification() throws Exception
	{
		final JSONSchemaPrune up = getUpdater();
		up.addPruneRoot("XJMF");
		up.addSingleMessage("SignalNotification");
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/signalnotification.json"));
	}

	@Test
	void testJSONSchemaUpdateXJMFSignalNotificationNoXJMF() throws Exception
	{
		final JSONSchemaPrune up = getUpdater();
		up.addPruneRoot("SignalNotification");
		up.addSingleMessage("SignalNotification");
		up.addOptional("Header");
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/signalnotification2.json"));
	}

	@Test
	void testJSONSchemaUpdateXJMFSignalResourceMedia() throws Exception
	{
		final JSONSchemaPrune up = getUpdater();
		up.addPruneRoot("XJMF");
		up.addSingleMessage("SignalResource");
		up.addSingleResource("Media");
		up.setRequireExplicitResource(true);
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/signalresmedia.json"));
	}

	@Test
	void testJSONSchemaUpdateXJMFSignalResourceMediaNoID() throws Exception
	{
		final JSONSchemaPrune up = getUpdater();
		up.addPruneRoot("XJMF");
		up.addSingleMessage("SignalResource");
		up.addSingleResource("Media");
		up.addPruneMore(ElementName.IDENTIFICATIONFIELD);
		up.addPruneMore(ElementName.MISDETAILS);
		up.addPruneMore(ElementName.MEDIALAYERS);

		up.addPruneKey(AttributeName.JOBID);
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/signalresmediajobid.json"));
	}

	@Test
	void testJSONSchemaUpdateXJMFSignalResourceMiscConsumable() throws Exception
	{
		final JSONSchemaPrune up = getUpdater();
		up.addPruneRoot("XJMF");
		up.addSingleMessage("SignalResource");
		up.addSingleResource(ElementName.MISCCONSUMABLE);
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/test/signalresmisc.json"));
	}

	@Test
	void testJSONSchemaUpdateXJMFSignalStatus() throws Exception
	{
		final JSONSchemaPrune up = getUpdater();
		up.addPruneRoot("XJMF");
		up.addSingleMessage("SignalStatus");
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/signalstatus.json"));
	}

	@Test
	void testPrune2() throws Exception
	{
		final JSONSchemaPrune up = getUpdater();
		up.addSingleMessage("SignalStatus");
		up.prune();
		up.addPruneRoot("XJMF");
		up.prune();
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/signalstatusPrune2.json"));
	}

	@Test
	void testJSONSchemaUpdateXJMFSignalStatusOnly() throws Exception
	{
		final JSONSchemaPrune up = getUpdater();
		up.addPruneRoot("SignalStatus");
		up.addSingleMessage("SignalStatus");
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/signalstatus2.json"));
	}

	@Test
	void testJSONSchemaUpdateXJMFSignalResourceMediaPart() throws Exception
	{
		final JSONSchemaPrune up = getUpdater();
		up.addPruneRoot("XJMF");
		up.addSingleMessage("SignalResource");
		up.addSingleResource("Media");
		up.addPartidkey(EnumPartIDKey.SheetName.getName());
		up.addPartidkey(EnumPartIDKey.Side.getName());
		up.addPartidkey(EnumPartIDKey.Separation.getName());
		up.addPartidkey(EnumPartIDKey.PartVersion.getName());
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/signalresmediapart.json"));
	}

	@Test
	void testSchemaIdDefaultSingleRoot() throws Exception
	{
		final JSONSchemaPrune up = getUpdaterWithSchemaId("https://example.org/schema/original.json");
		up.addPruneRoot("XJMF");
		up.prune();
		assertEquals("https://example.org/schema/XJMF", up.getString("$id"));
	}

	@Test
	void testSchemaIdExplicitOverrideAndReset() throws Exception
	{
		final JSONSchemaPrune up = getUpdaterWithSchemaId("https://example.org/schema/original.json");
		up.addPruneRoot("XJMF");
		up.setSchemaId("https://example.cip4.org/schema/custom-pruned.json");
		up.prune();
		assertEquals("https://example.cip4.org/schema/custom-pruned.json", up.getString("$id"));
		assertEquals("https://example.cip4.org/schema/custom-pruned.json", up.getSchemaId());
		up.setSchemaId(null);
		assertNull(up.getSchemaId());
		up.prune();
		assertEquals("https://example.org/schema/XJMF", up.getString("$id"));
	}

	@Test
	void testSchemaIdChainedPruningUsesOriginalId() throws Exception
	{
		final JSONSchemaPrune up = getUpdaterWithSchemaId("https://example.org/schema/original.json");
		up.addPruneRoot("XJMF");
		up.prune();
		assertEquals("https://example.org/schema/XJMF", up.getString("$id"));
		up.setPrune(Collections.singleton("SignalStatus"));
		up.prune();
		assertEquals("https://example.org/schema/SignalStatus", up.getString("$id"));
	}

	@Test
	void testSchemaIdUnchangedForNoOrMultipleRoots() throws Exception
	{
		final JSONSchemaPrune up = getUpdaterWithSchemaId("https://example.org/schema/original.json");
		up.prune();
		assertEquals("https://example.org/schema/original.json", up.getString("$id"));
		up.addPruneRoot("XJDF");
		up.addPruneRoot("XJMF");
		up.prune();
		assertEquals("https://example.org/schema/original.json", up.getString("$id"));
	}

	@Test
	void testSchemaIdMissingOriginalRemainsAbsent() throws Exception
	{
		final JSONSchemaPrune up = getUpdaterWithSchemaId(null);
		assertNull(up.getString("$id"));
		up.addPruneRoot("XJMF");
		up.prune();
		assertNull(up.getString("$id"));
	}

	@Test
	void testSchemaIdExplicitOverrideWithoutRoots() throws Exception
	{
		final JSONSchemaPrune up = getUpdaterWithSchemaId("https://example.org/schema/original.json");
		up.setSchemaId("https://example.org/schema/explicit-no-root.json");
		up.prune();
		assertEquals("https://example.org/schema/explicit-no-root.json", up.getString("$id"));
	}

	@Test
	void testSchemaIdExplicitOverrideRetainsExactNonNullValue() throws Exception
	{
		final JSONSchemaPrune up = getUpdaterWithSchemaId("https://example.org/schema/original.json");
		up.setSchemaId("");
		assertEquals("", up.getSchemaId());
		up.prune();
		assertEquals("", up.getString("$id"));
	}

	@Test
	void testSingleRootUpdatesTopLevelDescription() throws Exception
	{
		final JSONSchemaPrune up = getUpdaterWithSchemaId("https://example.org/schema/original.json");
		up.setObj("description", "top-level description");
		up.setObj("$defs/XJMF/description", "root description");
		up.addPruneRoot("XJMF");
		up.prune();
		assertEquals("root description", up.getString("description"));
	}

	@Test
	void testSingleRootKeepsTopLevelDescriptionWhenRootOrDescriptionMissing() throws Exception
	{
		final JSONSchemaPrune upMissingDescription = getUpdaterWithSchemaId("https://example.org/schema/original.json");
		upMissingDescription.setObj("description", "top-level description");
		upMissingDescription.remove("$defs/XJMF/description");
		upMissingDescription.addPruneRoot("XJMF");
		upMissingDescription.prune();
		assertEquals("top-level description", upMissingDescription.getString("description"));

		final JSONSchemaPrune upMissingRoot = getUpdaterWithSchemaId("https://example.org/schema/original.json");
		upMissingRoot.setObj("description", "top-level description");
		upMissingRoot.remove("$defs/XJMF");
		upMissingRoot.addPruneRoot("XJMF");
		upMissingRoot.prune();
		assertEquals("top-level description", upMissingRoot.getString("description"));
	}

	@Test
	void testJSONSchemaUpdateLower() throws Exception
	{
		final JSONSchemaPrune up = getUpdater();
		up.setJsonCase(eJSONCase.lower);
		up.prune();
		FileUtil.writeFile(up, new File(sm_dirTestDataTemp + "schema/Version_2_3/xjdf.lower.json"));
	}

	@Test
	void testPrunedSchemasAreValidAndReferencesResolvable() throws Exception
	{
		final SchemaRegistry metaRegistry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);
		final Schema metaSchema = metaRegistry.getSchema(SchemaLocation.of(SpecificationVersion.DRAFT_2020_12.getDialectId()));
		final JsonMapper mapper = new JsonMapper();
		final List<Executable> checks = new ArrayList<>();
		for (final PruneScenarioCase scenario : getValidationScenarios())
		{
			checks.add(() -> validateScenarioSchema(scenario, metaSchema, mapper));
		}
		assertAll("all prune scenarios should produce valid JSON Schemas with resolvable refs", checks);
	}

	@Test
	void testTraversalDetectsUnreachableBrokenRefs() throws Exception
	{
		final String schemaLocation = "https://example.invalid/cip4/broken-unreachable.json";
		final String schemaContent = "{\"$schema\":\"https://json-schema.org/draft/2020-12/schema\",\"type\":\"object\",\"$defs\":{\"Unused\":{\"$ref\":\"#/$defs/DoesNotExist\"}},\"properties\":{\"ok\":{\"type\":\"string\"}}}";
		final SchemaRegistry registry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12,
				builder -> builder.schemas(Collections.singletonMap(schemaLocation, schemaContent)));
		final JsonNode schemaNode = new JsonMapper().readTree(schemaContent);
		final List<String> unresolvedRefs = getBrokenRefsByTraversal(registry, schemaLocation, schemaNode);
		assertTrue(unresolvedRefs.contains("#/$defs/DoesNotExist"), "Traversal must detect unreachable broken ref: " + unresolvedRefs);
	}

	private void validateScenarioSchema(final PruneScenarioCase scenario, final Schema metaSchema, final JsonMapper mapper) throws Exception
	{
		final JSONSchemaPrune up = getUpdater();
		scenario.pruneScenario.configure(up);
		up.prune();
		final String schemaContent = up.toJSONString();
		final String schemaLocation = "https://example.invalid/cip4/pruned/" + scenario.name + ".json";
		final SchemaRegistry scenarioRegistry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12,
				builder -> builder.schemas(Collections.singletonMap(schemaLocation, schemaContent)));
		assertAll("scenario " + scenario.name, () ->
		{
			try
			{
				final Schema prunedSchema = scenarioRegistry.getSchema(SchemaLocation.of(schemaLocation));
				assertNotNull(prunedSchema, "schema did not compile for scenario " + scenario.name);
				prunedSchema.initializeValidators();
			}
			catch (final RuntimeException e)
			{
				throw new AssertionError("reference resolution failed for " + scenario.name + ": " + e.getMessage(), e);
			}
		}, () ->
		{
			final JsonNode schemaNode = mapper.readTree(schemaContent);
			final List<Error> metaErrors = metaSchema.validate(schemaNode);
			assertTrue(ContainerUtil.isEmpty(metaErrors), "meta-schema validation failed for " + scenario.name + ": " + metaErrors);
			final List<String> unresolvedRefs = getBrokenRefsByTraversal(scenarioRegistry, schemaLocation, schemaNode);
			assertTrue(ContainerUtil.isEmpty(unresolvedRefs), "broken references found by traversal for " + scenario.name + ": " + unresolvedRefs);
		});
	}

	private List<String> getBrokenRefsByTraversal(final SchemaRegistry registry, final String schemaLocation, final JsonNode schemaNode)
	{
		final Set<String> refs = new LinkedHashSet<>();
		collectRefs(new JSONObjHelper(schemaNode.toString()).getRootObject(), refs);
		final Set<String> brokenRefs = new LinkedHashSet<>();
		for (final String ref : refs)
		{
			if (ref.startsWith("#/"))
			{
				if (schemaNode.at(ref.substring(1)).isMissingNode())
				{
					brokenRefs.add(ref);
				}
			}
			else if ("#".equals(ref))
			{
				// valid reference to root
			}
			else
			{
				final String targetLocation = URI.create(schemaLocation).resolve(ref).toString();
				try
				{
					registry.getSchema(SchemaLocation.of(targetLocation));
				}
				catch (final RuntimeException e)
				{
					brokenRefs.add(ref);
				}
			}
		}
		return new ArrayList<>(brokenRefs);
	}

	private void collectRefs(final Object node, final Set<String> refs)
	{
		if (node == null)
		{
			return;
		}
		if (node instanceof JSONObject)
		{
			final JSONObject jo = (JSONObject) node;
			final Object refNode = jo.get("$ref");
			if (refNode instanceof String)
			{
				refs.add((String) refNode);
			}
			for (final Object value : jo.values())
			{
				collectRefs(value, refs);
			}
		}
		else if (node instanceof JSONArray)
		{
			for (final Object child : (JSONArray) node)
			{
				collectRefs(child, refs);
			}
		}
	}

	private List<PruneScenarioCase> getValidationScenarios()
	{
		final List<PruneScenarioCase> scenarios = new ArrayList<>();
		scenarios.add(new PruneScenarioCase("default", up ->
		{
			// no-op
		}));
		scenarios.add(new PruneScenarioCase("xjdf", up -> up.addPruneRoot("XJDF")));
		scenarios.add(new PruneScenarioCase("product", up ->
		{
			up.addPruneRoot("ProductList");
			up.addPruneMore(XJDFConstants.ResourceSet);
			up.addPruneMore(XJDFConstants.XJMF);
			up.addPruneMore(ElementName.AUDITPOOL);
			up.addSingleResource("fnarf");
		}));
		scenarios.add(new PruneScenarioCase("xjmf", up -> up.addPruneRoot("XJMF")));
		scenarios.add(new PruneScenarioCase("signalnotification", up ->
		{
			up.addPruneRoot("XJMF");
			up.addSingleMessage("SignalNotification");
		}));
		scenarios.add(new PruneScenarioCase("signalnotification2", up ->
		{
			up.addPruneRoot("SignalNotification");
			up.addSingleMessage("SignalNotification");
			up.addOptional("Header");
		}));
		scenarios.add(new PruneScenarioCase("signalresmedia", up ->
		{
			up.addPruneRoot("XJMF");
			up.addSingleMessage("SignalResource");
			up.addSingleResource("Media");
			up.setRequireExplicitResource(true);
		}));
		scenarios.add(new PruneScenarioCase("signalresmediajobid", up ->
		{
			up.addPruneRoot("XJMF");
			up.addSingleMessage("SignalResource");
			up.addSingleResource("Media");
			up.addPruneMore(ElementName.IDENTIFICATIONFIELD);
			up.addPruneMore(ElementName.MISDETAILS);
			up.addPruneMore(ElementName.MEDIALAYERS);
			up.addPruneKey(AttributeName.JOBID);
		}));
		scenarios.add(new PruneScenarioCase("signalresmisc", up ->
		{
			up.addPruneRoot("XJMF");
			up.addSingleMessage("SignalResource");
			up.addSingleResource(ElementName.MISCCONSUMABLE);
		}));
		scenarios.add(new PruneScenarioCase("signalstatus", up ->
		{
			up.addPruneRoot("XJMF");
			up.addSingleMessage("SignalStatus");
		}));
		scenarios.add(new PruneScenarioCase("signalstatusPrune2", up ->
		{
			up.addSingleMessage("SignalStatus");
			up.prune();
			up.addPruneRoot("XJMF");
			up.prune();
		}));
		scenarios.add(new PruneScenarioCase("signalstatus2", up ->
		{
			up.addPruneRoot("SignalStatus");
			up.addSingleMessage("SignalStatus");
		}));
		scenarios.add(new PruneScenarioCase("signalresmediapart", up ->
		{
			up.addPruneRoot("XJMF");
			up.addSingleMessage("SignalResource");
			up.addSingleResource("Media");
			up.addPartidkey(EnumPartIDKey.SheetName.getName());
			up.addPartidkey(EnumPartIDKey.Side.getName());
			up.addPartidkey(EnumPartIDKey.Separation.getName());
			up.addPartidkey(EnumPartIDKey.PartVersion.getName());
		}));
		scenarios.add(new PruneScenarioCase("xjdf.lower", up -> up.setJsonCase(eJSONCase.lower)));
		return scenarios;
	}

	@FunctionalInterface
	private interface PruneScenario
	{
		void configure(JSONSchemaPrune prune) throws Exception;
	}

	private static class PruneScenarioCase
	{
		final String name;
		final PruneScenario pruneScenario;

		PruneScenarioCase(final String name, final PruneScenario pruneScenario)
		{
			this.name = name;
			this.pruneScenario = pruneScenario;
		}
	}

	private JSONSchemaPrune getUpdaterWithSchemaId(final String schemaId) throws Exception
	{
		final JSONSchemaPrune source = getUpdater();
		final JSONObject seededSchema = (JSONObject) JSONObjHelper.getCopy(source.getRoot());
		if (schemaId == null)
		{
			seededSchema.remove("$id");
		}
		else
		{
			seededSchema.put("$id", schemaId);
		}
		return new JSONSchemaPrune(seededSchema);
	}

}
