package ar.gob.abc.dspace.xmlworkflow.state.actions;

import java.sql.SQLException;

import org.dspace.core.Context;
import org.dspace.xmlworkflow.WorkflowConfigurationException;
import org.dspace.xmlworkflow.state.actions.userassignment.ClaimAction;
import org.dspace.xmlworkflow.storedcomponents.XmlWorkflowItem;
import org.dspace.xmlworkflow.Role;
import org.dspace.eperson.EPerson;
import org.dspace.eperson.Group;
import org.dspace.services.factory.DSpaceServicesFactory;
import org.dspace.eperson.factory.EPersonServiceFactory;

/**
 * This class rejects the current step if the item submitter is member of the configured role. Otherwise, proceed normally as ClaimAction does.
 * @author "facundo@sedici.unlp.edu.ar"
 *
 */
public class RejectRole extends ClaimAction {

	public boolean isValidUserSelection(Context context, XmlWorkflowItem wfi, boolean hasUI) throws WorkflowConfigurationException, SQLException{
		
		Group group = DSpaceServicesFactory.getInstance().getServiceManager().getServiceByName(
			    "ePersonServiceFactory",
			    EPersonServiceFactory.class
			).getGroupService().findByName(context, "Grupos carga directa");
		boolean isBiblio = isBiblioM(group, wfi.getSubmitter());
		if(!isBiblio) {
			return super.isValidUserSelection(context, wfi, hasUI);
		}
		return !isBiblio;
	}
	
	private boolean isBiblioM(Group grupo, EPerson submitter) {
		if (grupo.getMembers().contains(submitter)){
			return true;
		} else {
			for (Group grupoHijo : grupo.getMemberGroups()) {
			    if (isBiblioM(grupoHijo, submitter)) {
			    	return true;
			    }
			}
		}
		return false;
	}
	
}
